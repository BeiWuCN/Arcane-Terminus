package com.beiwu.arcaneterminus.event;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.compat.ClaimProtection;
import com.beiwu.arcaneterminus.network.BlastCompletePayload;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.config.ATServerConfigs;
import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class OriginJarBlastJob {
    private static final int UPDATE_FLAGS = Block.UPDATE_KNOWN_SHAPE;
    private static final long NANOS_PER_TICK = 6_000_000L;
    private static final int MAX_SECTION_PACKETS_PER_TICK = 8;
    private static final Map<ServerLevel, ArrayDeque<OriginJarBlastJob>> QUEUES = new WeakHashMap<>();

    private final Set<UUID> viewers = new HashSet<>();
    private final BlockPos origin;
    private final int radius;
    private final int fringe;
    private final int outerRadius;
    private final int radiusSquared;
    private final int outerRadiusSquared;
    private final SimplexNoise edgeNoise;
    private final List<SectionCursor> sections = new ArrayList<>();
    private int sectionIndex;

    private OriginJarBlastJob(ServerLevel level, BlockPos origin, int radius, int fringe) {
        this.origin = origin;
        this.radius = radius;
        this.fringe = fringe;
        this.outerRadius = radius + fringe;
        this.radiusSquared = radius * radius;
        this.outerRadiusSquared = outerRadius * outerRadius;
        this.edgeNoise = new SimplexNoise(RandomSource.create(level.getSeed() ^ origin.asLong()));
        collectSections(level);
    }

    static void enqueue(ServerLevel level, BlockPos origin, int radius, int fringe) {
        if (level == null || origin == null) return;
        OriginJarBlastJob job = new OriginJarBlastJob(level, origin.immutable(), radius, fringe);
        if (job.sections.isEmpty()) return;
        QUEUES.computeIfAbsent(level, ignored -> new ArrayDeque<>()).addLast(job);
    }

    private void collectSections(ServerLevel level) {
        boolean respectClaims = ATServerConfigs.ORIGIN_JAR_RESPECT_CLAIMS.get();
        int minChunkX = (origin.getX() - outerRadius) >> 4;
        int maxChunkX = (origin.getX() + outerRadius) >> 4;
        int minChunkZ = (origin.getZ() - outerRadius) >> 4;
        int maxChunkZ = (origin.getZ() + outerRadius) >> 4;
        int minSection = Math.max(level.getMinSection(), (origin.getY() - outerRadius) >> 4);
        int maxSection = Math.min(level.getMaxSection() - 1, (origin.getY() + outerRadius) >> 4);
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                ChunkPos chunkPos = new ChunkPos(chunkX, chunkZ);
                if (respectClaims && ClaimProtection.isClaimed(level, chunkPos)) continue;
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) continue;
                for (int sectionY = minSection; sectionY <= maxSection; sectionY++) {
                    if (!sectionIntersects(chunkX, sectionY, chunkZ)) continue;
                    int sectionIndexInChunk = level.getSectionIndexFromSectionY(sectionY);
                    if (sectionIndexInChunk < 0 || sectionIndexInChunk >= level.getSectionsCount()) continue;
                    if (chunk.getSection(sectionIndexInChunk).hasOnlyAir()) continue;
                    sections.add(new SectionCursor(chunkX, sectionY, chunkZ));
                }
            }
        }
    }

    private boolean sectionIntersects(int chunkX, int sectionY, int chunkZ) {
        int minX = chunkX << 4;
        int minY = sectionY << 4;
        int minZ = chunkZ << 4;
        int maxX = minX + 15;
        int maxY = minY + 15;
        int maxZ = minZ + 15;
        int dx = origin.getX() < minX ? minX - origin.getX() : origin.getX() > maxX ? origin.getX() - maxX : 0;
        int dy = origin.getY() < minY ? minY - origin.getY() : origin.getY() > maxY ? origin.getY() - maxY : 0;
        int dz = origin.getZ() < minZ ? minZ - origin.getZ() : origin.getZ() > maxZ ? origin.getZ() - maxZ : 0;
        return dx * dx + dy * dy + dz * dz <= outerRadiusSquared;
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (QUEUES.isEmpty()) return;
        long deadline = System.nanoTime() + NANOS_PER_TICK;
        int packetBudget = MAX_SECTION_PACKETS_PER_TICK;
        Iterator<Map.Entry<ServerLevel, ArrayDeque<OriginJarBlastJob>>> iterator = QUEUES.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<ServerLevel, ArrayDeque<OriginJarBlastJob>> entry = iterator.next();
            ServerLevel level = entry.getKey();
            ArrayDeque<OriginJarBlastJob> queue = entry.getValue();
            if (level == null) {
                iterator.remove();
                continue;
            }
            while (!queue.isEmpty() && packetBudget > 0 && System.nanoTime() < deadline) {
                OriginJarBlastJob job = queue.peekFirst();
                int slice = job.sections.get(job.sectionIndex).chunkX;
                int sent = job.advance(level, deadline, packetBudget);
                packetBudget -= sent;
                if (job.isDone() || job.sections.get(job.sectionIndex).chunkX != slice) {
                    var payload = new BlastCompletePayload(level.dimension().location());
                    for (ServerPlayer player : level.players()) {
                        if (job.viewers.contains(player.getUUID())) player.connection.send(payload);
                    }
                }
                if (!job.isDone()) break;
                queue.pollFirst();
            }
            if (queue.isEmpty()) iterator.remove();
        }
    }

    private boolean isDone() {
        return sectionIndex >= sections.size();
    }

    private int advance(ServerLevel level, long deadline, int packetBudget) {
        int packets = 0;
        while (sectionIndex < sections.size() && packets < packetBudget) {
            if (System.nanoTime() >= deadline) break;
            SectionCursor cursor = sections.get(sectionIndex);
            LevelChunk chunk = level.getChunkSource().getChunkNow(cursor.chunkX, cursor.chunkZ);
            if (chunk == null || (ATServerConfigs.ORIGIN_JAR_RESPECT_CLAIMS.get()
                    && ClaimProtection.isClaimed(level, chunk.getPos()))) {
                sectionIndex++;
                continue;
            }
            int sectionIndexInChunk = level.getSectionIndexFromSectionY(cursor.sectionY);
            if (sectionIndexInChunk < 0 || sectionIndexInChunk >= level.getSectionsCount()) {
                sectionIndex++;
                continue;
            }
            LevelChunkSection section = chunk.getSection(sectionIndexInChunk);
            if (section.hasOnlyAir()) {
                sectionIndex++;
                continue;
            }
            boolean complete = processSection(level, section, cursor, deadline);
            if (flush(level, chunk, cursor, section)) packets++;
            if (!complete) break;
            sectionIndex++;
        }
        return packets;
    }

    private boolean processSection(ServerLevel level, LevelChunkSection section, SectionCursor cursor, long deadline) {
        WorldBorder border = level.getWorldBorder();
        int baseX = cursor.chunkX << 4;
        int baseY = cursor.sectionY << 4;
        int baseZ = cursor.chunkZ << 4;
        int originX = origin.getX();
        int originY = origin.getY();
        int originZ = origin.getZ();
        int guard = 0;
        while (cursor.cursor < 4096) {
            if ((guard++ & 127) == 0 && System.nanoTime() >= deadline) return false;
            int packed = cursor.cursor++;
            int localX = packed & 15;
            int localZ = (packed >> 4) & 15;
            int localY = packed >> 8;
            int x = baseX + localX;
            int y = baseY + localY;
            int z = baseZ + localZ;
            int dx = x - originX;
            int dy = y - originY;
            int dz = z - originZ;
            int distanceSquared = dx * dx + dy * dy + dz * dz;
            if (distanceSquared == 0 || distanceSquared > outerRadiusSquared) continue;
            if (distanceSquared > radiusSquared) {
                double distance = Math.sqrt(distanceSquared);
                double nx = dx / distance;
                double ny = dy / distance;
                double nz = dz / distance;
                double lobes = edgeNoise.getValue(3.4 * nx, 3.4 * ny, 3.4 * nz);
                double detail = edgeNoise.getValue(8.1 * nx, 8.1 * ny, 8.1 * nz);
                double extension = Mth.clamp((lobes + 0.23 + 0.20 * detail) / 0.75, 0.0, 1.0);
                if (distance > radius + fringe * extension) continue;
            }
            if (!border.isWithinBounds(x, z)) continue;
            BlockState state = section.getBlockState(localX, localY, localZ);
            if (state.isAir()) continue;
            BlockPos pos = new BlockPos(x, y, z);
            if (state.getDestroySpeed(level, pos) < 0 || state.is(ATBlocks.IRIDESCENT_WHITE_HOLE.get())) continue;
            if (!ClaimProtection.canBreak(level, pos, state)) continue;
            if (level.setBlock(pos, Blocks.AIR.defaultBlockState(), UPDATE_FLAGS)) {
                cursor.changed.add((short) ((localX << 8) | (localZ << 4) | localY));
            }
        }
        return true;
    }

    private boolean flush(ServerLevel level, LevelChunk chunk, SectionCursor cursor, LevelChunkSection section) {
        if (cursor.changed.isEmpty()) return false;
        SectionPos sectionPos = SectionPos.of(cursor.chunkX, cursor.sectionY, cursor.chunkZ);
        ClientboundSectionBlocksUpdatePacket packet = new ClientboundSectionBlocksUpdatePacket(sectionPos, cursor.changed, section);
        for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(chunk.getPos(), false)) {
            player.connection.send(packet);
            viewers.add(player.getUUID());
        }
        cursor.changed.clear();
        return true;
    }

    private static final class SectionCursor {
        private final int chunkX;
        private final int sectionY;
        private final int chunkZ;
        private final ShortSet changed = new ShortOpenHashSet();
        private int cursor;

        private SectionCursor(int chunkX, int sectionY, int chunkZ) {
            this.chunkX = chunkX;
            this.sectionY = sectionY;
            this.chunkZ = chunkZ;
        }
    }
}
