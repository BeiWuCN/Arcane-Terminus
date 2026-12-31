package com.beiwu.arcaneterminus.entity;

import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.event.EventHooks;
import com.beiwu.arcaneterminus.compat.ClaimProtection;
import com.leclowndu93150.thaumaturge.api.aspect.AspectIndexAccess;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.nodes.NodeType;
import com.leclowndu93150.thaumaturge.content.aura.node.NodeGenerator;
import com.leclowndu93150.thaumaturge.serialization.TTNbt;
import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;

final class ParadoxConsumption {
    private static final int PER_HOLE_PER_TICK = 768;
    private static final int PER_LEVEL_PER_TICK = 1536;
    private static final long CLEAR_NANOS_PER_TICK = 2_000_000L;
    private static final int CLEAR_TICKS = ParadoxBlackHoleEntity.LIFETIME - 60;
    static final int RIFT_RADIUS = 15;
    private static final int CRATER_RADIUS = RIFT_RADIUS * 18 / 10;
    private static final float NODE_ASPECT_FRACTION = 0.02F;
    private static final int UPDATE_FLAGS = Block.UPDATE_KNOWN_SHAPE;
    private static final List<BlockPos> CRATER_OFFSETS = buildOffsets();
    private static final Map<ServerLevel, TickBudget> LEVEL_BUDGETS = new WeakHashMap<>();
    private static final List<NodeType> OTHER_NODE_TYPES = Arrays.stream(NodeType.values())
            .filter(type -> type != NodeType.HUNGRY)
            .toList();

    private final ParadoxBlackHoleEntity hole;
    private final ArrayDeque<BlockPos> pending = new ArrayDeque<>();
    private final Map<SectionPos, ShortSet> changedSections = new HashMap<>();
    private AspectList aspects = AspectList.EMPTY;
    private long budgetTick = Long.MIN_VALUE;
    private int attempts;
    private boolean nodeCreated;
    private boolean needsPrepare;
    private Vec3 center = Vec3.ZERO;

    ParadoxConsumption(ParadoxBlackHoleEntity hole) {
        this.hole = hole;
    }

    private static List<BlockPos> buildOffsets() {
        var list = new ArrayList<BlockPos>();
        for (int x = -CRATER_RADIUS; x <= CRATER_RADIUS; x++) {
            for (int y = -CRATER_RADIUS; y <= CRATER_RADIUS; y++) {
                for (int z = -CRATER_RADIUS; z <= CRATER_RADIUS; z++) {
                    if (x * x + y * y + z * z <= CRATER_RADIUS * CRATER_RADIUS) {
                        list.add(new BlockPos(x, y, z));
                    }
                }
            }
        }
        list.sort(Comparator.comparingInt(pos -> pos.getX() * pos.getX() + pos.getY() * pos.getY() + pos.getZ() * pos.getZ()));
        return List.copyOf(list);
    }

    void prepare(Vec3 center) {
        if (!(hole.level() instanceof ServerLevel level)) {
            return;
        }
        this.center = center;
        needsPrepare = false;
        BlockPos origin = BlockPos.containing(center);
        pending.clear();
        for (BlockPos offset : CRATER_OFFSETS) {
            BlockPos pos = origin.offset(offset);
            if (level.isInWorldBounds(pos) && level.isLoaded(pos) && !level.isEmptyBlock(pos)) {
                pending.add(pos);
            }
        }
        hole.setCraterRadius(CRATER_RADIUS);
    }

    void tick(ServerLevel level, int age) {
        if (!EventHooks.canEntityGrief(level, hole)) return;
        if (needsPrepare) {
            prepare(center);
        }
        int remainingTicks = Math.max(1, CLEAR_TICKS - age);
        int batch = (pending.size() + remainingTicks - 1) / remainingTicks;
        boolean finish = age >= CLEAR_TICKS;
        long deadline = System.nanoTime() + CLEAR_NANOS_PER_TICK;
        for (int i = 0; i < batch && !pending.isEmpty(); i++) {
            if (!finish && !takeBudget(level)) {
                break;
            }
            if (System.nanoTime() >= deadline) {
                break;
            }
            clear(level, pending.removeFirst());
        }
        if (age >= ParadoxBlackHoleEntity.LIFETIME - 1) {
            while (!pending.isEmpty()) {
                clear(level, pending.removeFirst());
            }
        }
        flushClientUpdates(level);
    }

    private boolean takeBudget(ServerLevel level) {
        long now = level.getGameTime();
        if (budgetTick != now) {
            budgetTick = now;
            attempts = 0;
        }
        TickBudget shared = LEVEL_BUDGETS.computeIfAbsent(level, ignored -> new TickBudget());
        if (shared.tick != now) {
            shared.tick = now;
            shared.attempts = 0;
        }
        if (attempts >= PER_HOLE_PER_TICK || shared.attempts >= PER_LEVEL_PER_TICK) {
            return false;
        }
        attempts++;
        shared.attempts++;
        return true;
    }

    private void clear(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos) || !level.isInWorldBounds(pos)
                || !level.getWorldBorder().isWithinBounds(pos)
                || ClaimProtection.isClaimed(level, new ChunkPos(pos))) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0F) {
            return;
        }
        if (ClaimProtection.canBreak(level, pos, state)) replace(level, pos, state);
    }

    private void replace(ServerLevel level, BlockPos pos, BlockState before) {
        if (!level.setBlock(pos, Blocks.AIR.defaultBlockState(), UPDATE_FLAGS)) {
            return;
        }
        hole.absorb(1);
        for (var entry : AspectIndexAccess.of(before.getBlock().asItem()).entries()) {
            addAspect(entry.aspect(), entry.amount());
        }
        var fluid = before.getFluidState();
        if (fluid.is(FluidTags.WATER) || fluid.is(FluidTags.LAVA)) {
            var type = fluid.is(FluidTags.WATER) ? TTAspects.AQUA : TTAspects.IGNIS;
            addAspect(level.registryAccess().lookupOrThrow(type.registryKey()).getOrThrow(type), 1);
        }
        SectionPos sectionPos = SectionPos.of(pos);
        short local = (short) (((pos.getX() & 15) << 8) | ((pos.getZ() & 15) << 4) | (pos.getY() & 15));
        changedSections.computeIfAbsent(sectionPos, ignored -> new ShortOpenHashSet()).add(local);
    }

    private void flushClientUpdates(ServerLevel level) {
        if (changedSections.isEmpty()) {
            return;
        }
        for (var entry : changedSections.entrySet()) {
            SectionPos sectionPos = entry.getKey();
            LevelChunk chunk = level.getChunkSource().getChunkNow(sectionPos.x(), sectionPos.z());
            if (chunk == null) continue;
            LevelChunkSection section = chunk.getSection(level.getSectionIndexFromSectionY(sectionPos.y()));
            var packet = new ClientboundSectionBlocksUpdatePacket(sectionPos, entry.getValue(), section);
            for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(chunk.getPos(), false)) {
                player.connection.send(packet);
            }
        }
        changedSections.clear();
    }

    private void addAspect(Holder<IAspect> aspect, int amount) {
        if (amount > 0) {
            aspects = aspects.add(aspect, amount);
        }
    }

    void createNode(ServerLevel level) {
        if (nodeCreated || !EventHooks.canEntityGrief(level, hole)) {
            return;
        }
        nodeCreated = true;
        AspectList nodeAspects = AspectList.EMPTY;
        for (AspectInstance entry : aspects.entries()) {
            int scaled = Math.max(1, Math.round(entry.amount() * NODE_ASPECT_FRACTION));
            nodeAspects = nodeAspects.add(entry.aspect(), scaled);
        }
        if (nodeAspects.isEmpty()) {
            var perditio = level.registryAccess()
                    .lookupOrThrow(TTAspects.PERDITIO.registryKey())
                    .getOrThrow(TTAspects.PERDITIO);
            nodeAspects = AspectList.EMPTY.add(perditio, 16);
        }
        var random = level.getRandom();
        NodeType type = random.nextInt(10) < 3 ? NodeType.HUNGRY
                : OTHER_NODE_TYPES.get(random.nextInt(OTHER_NODE_TYPES.size()));
        BlockPos origin = BlockPos.containing(center);
        var positions = new ArrayList<BlockPos>();
        for (BlockPos pos : BlockPos.withinManhattan(origin, 3, 3, 3)) {
            if (level.isInWorldBounds(pos) && level.getWorldBorder().isWithinBounds(pos)
                    && level.isLoaded(pos) && level.isEmptyBlock(pos)) {
                positions.add(pos.immutable());
            }
        }
        positions.sort(Comparator.comparingDouble(pos -> center.distanceToSqr(Vec3.atCenterOf(pos))));
        for (BlockPos pos : positions) {
            if (ClaimProtection.isClaimed(level, new ChunkPos(pos))) continue;
            if (NodeGenerator.createNodeAt(level, pos, type, null, nodeAspects)) {
                return;
            }
        }
    }

    void load(CompoundTag tag) {
        pending.clear();
        needsPrepare = false;
        aspects = TTNbt.read(tag, "ParadoxAspects", AspectList.CODEC, hole.registryAccess())
                .orElse(AspectList.EMPTY);
        nodeCreated = tag.getBoolean("ParadoxNodeCreated");
        if (tag.contains("ParadoxCraterX")) {
            center = new Vec3(
                    tag.getDouble("ParadoxCraterX"),
                    tag.getDouble("ParadoxCraterY"),
                    tag.getDouble("ParadoxCraterZ"));
            needsPrepare = true;
        }
    }

    void save(CompoundTag tag) {
        if (!center.equals(Vec3.ZERO)) {
            tag.putDouble("ParadoxCraterX", center.x);
            tag.putDouble("ParadoxCraterY", center.y);
            tag.putDouble("ParadoxCraterZ", center.z);
        }
        if (!aspects.isEmpty()) {
            TTNbt.store(tag, "ParadoxAspects", AspectList.CODEC, hole.registryAccess(), aspects);
        }
        tag.putBoolean("ParadoxNodeCreated", nodeCreated);
    }

    private static final class TickBudget {
        private long tick = Long.MIN_VALUE;
        private int attempts;
    }
}
