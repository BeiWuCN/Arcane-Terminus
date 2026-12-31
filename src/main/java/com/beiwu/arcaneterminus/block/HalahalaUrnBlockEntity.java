package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.config.ATServerConfigs;
import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATDataComponents;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.entity.ThaumaturgeEntityTypeTags;
import com.leclowndu93150.thaumaturge.api.entity.trait.MobTraits;
import com.leclowndu93150.thaumaturge.api.taint.ITaintBlock;
import com.leclowndu93150.thaumaturge.api.taint.TaintApi;
import com.leclowndu93150.thaumaturge.content.blockentity.AbstractSyncedBlockEntity;
import com.leclowndu93150.thaumaturge.content.effect.EffectDispatch;
import com.leclowndu93150.thaumaturge.content.taint.ecology.TaintBiomeManager;
import com.leclowndu93150.thaumaturge.content.taint.flux.PhysicalFlux;
import com.leclowndu93150.thaumaturge.content.taint.flux.PhysicalFluxBlock;
import com.leclowndu93150.thaumaturge.network.ClientboundAuraSnapshotPayload;
import com.leclowndu93150.thaumaturge.registry.TTBiomeTags;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTMobEffects;
import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class HalahalaUrnBlockEntity extends AbstractSyncedBlockEntity {
    private static final GameProfile PROFILE = new GameProfile(
            UUID.fromString("a63f7f66-a508-43c6-8ce5-a528dc00049c"), "[HalahalaUrn]");
    private static final int LEGACY_FLUX_PER_SEED = 50;
    private static final Map<Integer, List<ChunkPos>> AREAS = new ConcurrentHashMap<>();
    private static final int VERTICAL_RANGE = 32;
    private static final int CLEANUP_NEIGHBORS_PER_PULSE = 6;
    private static final int NEARBY_CHUNKS = 5 * 5;
    private static final int FLUX_PER_CHUNK_PER_TICK = 50;
    private static final int TARGETS_PER_CHUNK = 12;
    private static final int[] BLOCK_ORDER = shuffledSection();
    private static final int SCANS_PER_PULSE = 8192;
    private static final int TARGETS_PER_PULSE = 24;
    private static final int BIOME_COLUMNS_PER_PULSE = 2;
    private static final int SEED_FLUX_PER_PULSE = 550;
    private ItemStack catalyst = ItemStack.EMPTY;
    private boolean running;
    private int pendingSeeds;
    private long storedFlux;
    private double fraction;
    private int cursor;
    private int areaRadius = -1;
    private int outerOffset;
    private final Int2IntLinkedOpenHashMap pendingCleanup = new Int2IntLinkedOpenHashMap();

    private static final class CleanupBudget {
        int scans = SCANS_PER_PULSE;
        int targets = TARGETS_PER_PULSE;
        int columns = BIOME_COLUMNS_PER_PULSE;
        int effects = 2;
    }

    public HalahalaUrnBlockEntity(BlockPos pos, BlockState state) {
        super(ATBlockEntities.HALAHALA_URN.get(), pos, state);
    }

    public ItemStack catalyst() {
        return catalyst;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        if (this.running == running) return;
        this.running = running;
        setChangedAndSync();
    }

    public ATDataComponents.UrnFlux storedFlux() {
        return new ATDataComponents.UrnFlux(storedFlux, fraction);
    }

    public int pendingSeeds() {
        return pendingSeeds;
    }

    public boolean releaseVis(ServerLevel server) {
        if (level != server || isRemoved() || !catalyst.isEmpty() || (storedFlux == 0 && fraction == 0)) return false;
        var before = storedFlux();
        var remaining = UrnAuraRelease.spread(server, worldPosition, effectiveRadius(server), before);
        if (before.equals(remaining)) return false;
        storedFlux = remaining.whole();
        fraction = remaining.fraction();
        setChangedAndSync();
        return true;
    }

    public void insert(ItemStack stack) {
        if (!catalyst.isEmpty() || !stack.is(TTItems.VOID_SEED)) return;
        catalyst = stack.split(1);
        setChangedAndSync();
    }

    public ItemStack removeCatalyst() {
        ItemStack result = catalyst;
        catalyst = ItemStack.EMPTY;
        setChangedAndSync();
        return result;
    }

    ItemStack removePendingSeeds() {
        if (pendingSeeds == 0) return ItemStack.EMPTY;
        var stack = new ItemStack(TTItems.VOID_SEED.get(), Math.min(pendingSeeds, TTItems.VOID_SEED.get().getDefaultMaxStackSize()));
        pendingSeeds -= stack.getCount();
        setChanged();
        return stack;
    }

    private boolean eject(ServerLevel server) {
        if (pendingSeeds == 0) return true;
        int count = Math.min(pendingSeeds, TTItems.VOID_SEED.get().getDefaultMaxStackSize());
        var output = new ItemEntity(server, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
                worldPosition.getZ() + 0.5, new ItemStack(TTItems.VOID_SEED.get(), count),
                0.0, 0.16, 0.0);
        output.setDefaultPickUpDelay();
        if (!server.addFreshEntity(output)) return false;
        pendingSeeds -= count;
        setChanged();
        return pendingSeeds == 0;
    }

    public static void tick(Level world, BlockPos pos, BlockState state, HalahalaUrnBlockEntity urn) {
        if (!urn.running || !(world instanceof ServerLevel server)
                || (world.getGameTime() + pos.hashCode()) % ATServerConfigs.URN_INTERVAL.getAsInt() != 0) return;
        urn.absorb(server);
    }

    public void absorb(ServerLevel server) {
        if (!running || level != server || isRemoved()) return;
        boolean canProduce = eject(server);
        if (isRemoved()) return;
        int radius = effectiveRadius(server);
        List<ChunkPos> area = areaForRadius(radius);
        if (areaRadius != radius) {
            areaRadius = radius;
            cursor = 0;
            outerOffset = area.size() > NEARBY_CHUNKS
                    ? Math.floorMod(Mth.murmurHash3Mixer(worldPosition.hashCode()), area.size() - NEARBY_CHUNKS) : 0;
            pendingCleanup.clear();
        }
        ChunkPos center = new ChunkPos(worldPosition);
        absorbFlux(server, center, area);
        int cost = ATServerConfigs.URN_FLUX_PER_SEED.getAsInt();
        if (canProduce && !catalyst.isEmpty() && storedFlux >= cost) {
            pendingSeeds = (int) Math.min(catalyst.getMaxStackSize(), Math.min(storedFlux, SEED_FLUX_PER_PULSE) / cost);
            storedFlux -= (long) pendingSeeds * cost;
            setChanged();
            eject(server);
        }
        if (!running || isRemoved()) return;
        int end = Math.min(cursor + CLEANUP_NEIGHBORS_PER_PULSE, area.size() - 1);
        cleanse(server, center, area, end);
        cursor = end == area.size() - 1 ? 0 : end;
    }

    private void absorbFlux(ServerLevel server, ChunkPos center, List<ChunkPos> area) {
        int perChunk = FLUX_PER_CHUNK_PER_TICK * ATServerConfigs.URN_INTERVAL.getAsInt();
        int sources = 0;
        double collected = 0;
        long room = Long.MAX_VALUE - storedFlux;
        LongOpenHashSet changed = null;
        for (int i = 0; i < area.size() && collected < room; i++) {
            var chunk = tickingChunk(server, center, area, i);
            if (chunk == null) continue;
            BlockPos sample = chunk.getPos().getMiddleBlockPosition(worldPosition.getY());
            double limit = Math.min(perChunk, room - collected);
            float amount = (float) limit;
            if (amount > limit) amount = Math.nextDown(amount);
            float drained = AuraHelper.drainFlux(server, sample, amount, false);
            if (!(drained > 0)) continue;
            collected += drained;
            if (!server.players().isEmpty()) {
                if (changed == null) changed = new LongOpenHashSet();
                changed.add(chunk.getPos().toLong());
            }
            if (sources++ < 2) {
                Vec3 direction = new Vec3(chunk.getPos().x - center.x, 0, chunk.getPos().z - center.z);
                if (direction.lengthSqr() == 0) {
                    double angle = server.random.nextDouble() * Math.PI * 2;
                    direction = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                }
                stream(server, Vec3.atCenterOf(worldPosition).add(direction.normalize().scale(3))
                        .add(0, server.random.nextDouble() * 1.5, 0));
            }
        }
        if (collected > 0) store(collected);
        if (changed == null) return;
        for (var player : server.players()) {
            var chunk = player.chunkPosition();
            if (!changed.contains(chunk.toLong())) continue;
            var aura = AuraHelper.of(server, chunk);
            PacketDistributor.sendToPlayer(player, new ClientboundAuraSnapshotPayload(
                    chunk.x, chunk.z, aura.getBase(), aura.getVis(), aura.getFlux()));
        }
    }

    private static List<ChunkPos> areaForRadius(int radius) {
        return AREAS.computeIfAbsent(radius, value -> {
            var area = new ArrayList<ChunkPos>();
            var random = new Random(0x5A17);
            for (var pos : BlockPos.spiralAround(BlockPos.ZERO, value, Direction.EAST, Direction.SOUTH)) {
                area.add(new ChunkPos(pos.getX(), pos.getZ()));
            }
            // Visit the two nearest rings first, then spread work over the entire remaining area.
            if (value >= 1) Collections.shuffle(area.subList(1, 9), random);
            if (value >= 2) Collections.shuffle(area.subList(9, NEARBY_CHUNKS), random);
            if (value > 2) Collections.shuffle(area.subList(NEARBY_CHUNKS, area.size()), random);
            return List.copyOf(area);
        });
    }

    private static int effectiveRadius(ServerLevel server) {
        return Math.min(ATServerConfigs.URN_RANGE.getAsInt(), server.getServer().getPlayerList().getSimulationDistance());
    }

    private LevelChunk tickingChunk(ServerLevel server, ChunkPos center, List<ChunkPos> area, int index) {
        if (index >= NEARBY_CHUNKS) {
            index += outerOffset;
            if (index >= area.size()) index -= area.size() - NEARBY_CHUNKS;
        }
        ChunkPos offset = area.get(index);
        int x = center.x + offset.x;
        int z = center.z + offset.z;
        return tickingChunk(server, x, z);
    }

    static LevelChunk tickingChunk(ServerLevel server, int x, int z) {
        long key = ChunkPos.asLong(x, z);
        var source = server.getChunkSource();
        return source.isPositionTicking(key) && server.areEntitiesLoaded(key) ? source.getChunkNow(x, z) : null;
    }

    private void store(double amount) {
        double total = fraction + amount;
        long whole = (long) total;
        storedFlux += whole;
        fraction = total - whole;
        setChanged();
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        if (storedFlux > 0 || fraction > 0) {
            builder.set(ATDataComponents.URN_FLUX.get(), storedFlux());
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        var flux = input.get(ATDataComponents.URN_FLUX.get());
        if (flux != null) {
            storedFlux = flux.whole();
            fraction = flux.fraction();
        }
    }

    private void stream(ServerLevel server, Vec3 from) {
        EffectDispatch.spawnEssentiaStream(server, from, Vec3.atCenterOf(worldPosition).add(0, 0.52, 0),
                0x8625BC, 0, server.random.nextInt(8), 0.055F, 16, 0.0);
    }

    private void cleanse(ServerLevel server, ChunkPos center, List<ChunkPos> area, int end) {
        var actor = FakePlayerFactory.get(server, PROFILE);
        actor.setPos(worldPosition.getCenter());
        var budget = new CleanupBudget();
        // Give the oldest unfinished chunk first use of the shared budget.
        int retry = pendingCleanup.isEmpty() ? -1 : pendingCleanup.firstIntKey();
        if (retry >= 0) {
            pendingCleanup.getAndMoveToLast(retry);
            cleanseChunk(server, actor, center, area, retry, budget);
        }
        if (retry != 0 && cursor % (CLEANUP_NEIGHBORS_PER_PULSE * 4) == 0) {
            cleanseChunk(server, actor, center, area, 0, budget);
        }
        for (int index = cursor + 1; index <= end; index++) {
            if (index != retry) cleanseChunk(server, actor, center, area, index, budget);
        }
    }

    private void cleanseChunk(ServerLevel server, ServerPlayer actor, ChunkPos center, List<ChunkPos> area,
                              int index, CleanupBudget budget) {
        if (!running || isRemoved()) return;
        var chunk = tickingChunk(server, center, area, index);
        if (chunk == null) {
            pendingCleanup.remove(index);
            return;
        }
        cleanseMobs(server, actor, chunk.getPos(), budget);
        boolean moreBiomes = restoreBiomes(server, actor, chunk, budget);
        int next = cleanBlocks(server, actor, chunk, pendingCleanup.get(index), budget);
        if (moreBiomes || next >= 0) pendingCleanup.put(index, Math.max(0, next));
        else pendingCleanup.remove(index);
    }

    private void cleanseMobs(ServerLevel server, ServerPlayer actor, ChunkPos bounds, CleanupBudget budget) {
        int y = worldPosition.getY();
        var area = new AABB(bounds.getMinBlockX(), y - VERTICAL_RANGE, bounds.getMinBlockZ(),
                bounds.getMaxBlockX() + 1, y + VERTICAL_RANGE + 1, bounds.getMaxBlockZ() + 1);
        var mobs = new ArrayList<Mob>();
        server.getEntities(EntityTypeTest.forClass(Mob.class), area,
                mob -> area.contains(mob.position()) && mob.isAlive()
                        && (MobTraits.isTainted(mob) || mob.hasEffect(TTMobEffects.FLUX_TAINT)), mobs, 16);
        for (Mob mob : mobs) {
            if (!running || isRemoved()) break;
            if (!server.isLoaded(mob.blockPosition())) continue;
            if (!mob.isAlive() || mob.isInvulnerable() || !server.mayInteract(actor, mob.blockPosition())
                    || !actor.canAttack(mob) || !mob.isAttackable() || !server.getWorldBorder().isWithinBounds(mob.blockPosition())
                    || !CommonHooks.onPlayerAttackTarget(actor, mob) || !running || isRemoved() || !mob.isAlive()
                    || mob.level() != server || !area.contains(mob.position())) continue;
            boolean changed = mob.getType().is(ThaumaturgeEntityTypeTags.TAINTED)
                    ? mob.hurt(server.damageSources().playerAttack(actor), mob.getMaxHealth() * 2)
                    : cureInfection(mob);
            if (changed && budget.effects-- > 0) stream(server, mob.getEyePosition());
        }
    }

    private static boolean cureInfection(Mob mob) {
        boolean changed = mob.removeEffect(TTMobEffects.FLUX_TAINT);
        for (var trait : List.copyOf(MobTraits.traits(mob))) {
            if (!trait.value().isTaint()) continue;
            boolean hostileAi = trait.value().replacesNativeAi(mob);
            if (!MobTraits.remove(mob, trait)) continue;
            changed = true;
            if (hostileAi) {
                mob.setTarget(null);
                mob.getNavigation().stop();
            }
        }
        if (changed && mob.getHealth() > mob.getMaxHealth()) mob.setHealth(mob.getMaxHealth());
        return changed;
    }

    private static int taintedColumns(LevelChunk chunk) {
        int columns = 0;
        for (var section : chunk.getSections()) {
            if (!section.getBiomes().maybeHas(biome -> biome.is(TTBiomeTags.IS_TAINTED))) continue;
            for (int remaining = ~columns & 0xffff; remaining != 0; remaining &= remaining - 1) {
                int column = Integer.numberOfTrailingZeros(remaining);
                for (int y = 0; y < 4; y++) {
                    if (section.getNoiseBiome(column & 3, y, column >> 2).is(TTBiomeTags.IS_TAINTED)) {
                        columns |= 1 << column;
                        break;
                    }
                }
            }
            if (columns == 0xffff) break;
        }
        return columns;
    }

    private boolean restoreBiomes(ServerLevel server, ServerPlayer actor, LevelChunk chunk, CleanupBudget budget) {
        int y = worldPosition.getY();
        ChunkPos bounds = chunk.getPos();
        boolean pressure = TaintApi.getEcologicalPressure(server, bounds.getMiddleBlockPosition(y)) > 0;
        int tainted = taintedColumns(chunk);
        int candidates = pressure ? 0xffff : tainted;
        while (candidates != 0 && running && !isRemoved()) {
            if (budget.columns == 0 && !pressure) return true;
            int dirty = tainted & candidates;
            int column = randomColumn(server, dirty != 0 ? dirty : candidates);
            candidates &= ~(1 << column);
            BlockPos sample = bounds.getBlockAt((column & 3) * 4, y, (column >> 2) * 4);
            if (!mayClean(server, actor, sample, chunk.getBlockState(sample))) continue;
            if (pressure) {
                TaintApi.cleanEcologicalPressure(server, sample, 1.0F);
                pressure = false;
                candidates &= tainted;
            }
            if ((tainted & (1 << column)) == 0) continue;
            // Each restore rewrites and resends the chunk, even for one 4x4 column.
            if (budget.columns == 0) return true;
            budget.columns--;
            if (running && !isRemoved() && TaintBiomeManager.restoreColumn(server, sample)) {
                return (candidates & tainted) != 0;
            }
        }
        return false;
    }

    private static int randomColumn(ServerLevel server, int columns) {
        int skip = server.random.nextInt(Integer.bitCount(columns));
        while (skip-- > 0) columns &= columns - 1;
        return Integer.numberOfTrailingZeros(columns);
    }

    private boolean mayClean(ServerLevel server, ServerPlayer actor, BlockPos pos, BlockState state) {
        return server.getWorldBorder().isWithinBounds(pos) && server.mayInteract(actor, pos)
                && !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(server, pos, state, actor)).isCanceled()
                && running && !isRemoved() && server.isLoaded(pos) && server.getBlockState(pos) == state;
    }

    private static boolean isCorruption(BlockState state) {
        return state.getBlock() instanceof ITaintBlock || state.getBlock() instanceof PhysicalFluxBlock;
    }

    private static int[] shuffledSection() {
        int[] order = new int[LevelChunkSection.SECTION_SIZE];
        var random = new Random(0x5A17);
        for (int i = 0; i < order.length; i++) {
            int j = random.nextInt(i + 1);
            order[i] = order[j];
            order[j] = i;
        }
        return order;
    }

    private int cleanBlocks(ServerLevel server, ServerPlayer actor, LevelChunk chunk, int offset, CleanupBudget budget) {
        int bottom = Math.max(worldPosition.getY() - VERTICAL_RANGE, server.getMinBuildHeight());
        int top = Math.min(worldPosition.getY() + VERTICAL_RANGE, server.getMaxBuildHeight() - 1);
        int first = bottom >> 4;
        int count = (top >> 4) - first + 1;
        int seed = Mth.murmurHash3Mixer(chunk.getPos().hashCode() ^ worldPosition.hashCode());
        int start = Math.floorMod(seed, count);
        int attempts = 0;
        while (offset < count * BLOCK_ORDER.length) {
            int pass = offset / BLOCK_ORDER.length;
            int sectionY = first + (start + pass) % count;
            var section = chunk.getSection(chunk.getSectionIndexFromSectionY(sectionY));
            int end = (pass + 1) * BLOCK_ORDER.length;
            if (section.hasOnlyAir() || !section.maybeHas(HalahalaUrnBlockEntity::isCorruption)) {
                offset = end;
                continue;
            }
            // XOR gives each section its own permutation without allocating a new scan order.
            int mask = Mth.murmurHash3Mixer(seed + sectionY) & (BLOCK_ORDER.length - 1);
            while (offset < end) {
                if (!running || isRemoved() || Long.MAX_VALUE - storedFlux < PhysicalFlux.MAX_QUANTA) return -1;
                if (budget.scans == 0 || budget.targets == 0 || attempts == TARGETS_PER_CHUNK) return offset;
                budget.scans--;
                int local = BLOCK_ORDER[offset++ % BLOCK_ORDER.length] ^ mask;
                int y = (sectionY << 4) + (local >> 8);
                if (y < bottom || y > top) continue;
                int x = local & 15;
                int z = (local >> 4) & 15;
                var state = section.getBlockState(x, y & 15, z);
                if (!isCorruption(state)) continue;
                attempts++;
                budget.targets--;
                var target = chunk.getPos().getBlockAt(x, y, z);
                if (mayClean(server, actor, target, state) && cleanBlock(server, target, state)) {
                    if (budget.effects-- > 0) stream(server, target.getCenter());
                }
            }
        }
        return -1;
    }

    private boolean cleanBlock(ServerLevel server, BlockPos target, BlockState state) {
        int recovered = 0;
        if (state.getBlock() instanceof ITaintBlock taint) {
            taint.decay(server, target, state);
            if (server.getBlockState(target) == state) return false;
            recovered = 1;
        }
        recovered = Math.max(recovered, PhysicalFlux.reduce(server, target, PhysicalFlux.MAX_QUANTA));
        if (recovered == 0) return false;
        store(recovered);
        return true;
    }

    @Override
    protected void writeClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("Running", running);
        if (!catalyst.isEmpty()) tag.put("Catalyst", catalyst.save(registries));
        if (catalyst.isEmpty()) tag.putBoolean("Empty", true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        writeClientData(tag, registries);
        tag.putInt("Produced", pendingSeeds);
        tag.putLong("FluxWhole", storedFlux);
        tag.putDouble("FluxFraction", fraction);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        running = tag.getBoolean("Running");
        catalyst = ItemStack.parseOptional(registries, tag.getCompound("Catalyst"));
        int limit = TTItems.VOID_SEED.get().getDefaultMaxStackSize() + 458 / LEGACY_FLUX_PER_SEED;
        pendingSeeds = Math.clamp(tag.getInt("Produced"), 0, limit);
        if (tag.contains("FluxWhole")) {
            storedFlux = Math.max(0L, tag.getLong("FluxWhole"));
            fraction = tag.getDouble("FluxFraction");
            if (!(fraction >= 0 && fraction < 1)) fraction = 0;
            return;
        }
        double progress = tag.getDouble("StoredFlux");
        if (!tag.contains("StoredFlux") && tag.contains("Progress")) {
            // Old saves included flux already spent on the two earlier harvests.
            double old = tag.getDouble("Progress");
            if (old >= 0 && old < 935) {
                progress = old - (old >= 477 ? 477 : old >= 199 ? 199 : 0);
            }
        }
        if (!(progress >= 0 && progress < 458)) progress = 0;
        pendingSeeds = Math.min(limit, pendingSeeds + (int) (progress / LEGACY_FLUX_PER_SEED));
        progress %= LEGACY_FLUX_PER_SEED;
        storedFlux = (long) progress;
        fraction = progress - storedFlux;
    }
}
