package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.mixin.EssentiaSourcesAccessor;
import com.beiwu.arcaneterminus.network.MatrixFlowPayload;
import com.leclowndu93150.thaumaturge.api.aspect.AspectCapabilities;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.IAspectContainer;
import com.leclowndu93150.thaumaturge.api.aspect.IAspectSource;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import com.leclowndu93150.thaumaturge.content.infusion.EssentiaSources;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionCraftJob;
import com.leclowndu93150.thaumaturge.content.world.LoadedChunks;
import com.leclowndu93150.thaumaturge.content.world.space.LevelSpaces;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class LimitMatrixDrain {
    private static final int UNITS_PER_CYCLE = 50;
    private static final int RETRY_TICKS = 20;
    private static final int RESCAN_TICKS = 100;
    private final BlockEntityInfusionMatrix matrix;
    private final InfusionCraftJob job;
    private final long startedAt;
    private final Set<Holder<IAspect>> drawn = new HashSet<>();
    private final List<Candidate> candidates = new ArrayList<>();
    private List<BlockCapabilityCache<IAspectContainer, Direction>> sources;
    private long sortedAt = Long.MIN_VALUE;
    private long retryAt;
    private long rescanAt;
    private boolean draining;

    public LimitMatrixDrain(BlockEntityInfusionMatrix matrix, InfusionCraftJob job, long startedAt) {
        this.matrix = matrix;
        this.job = job;
        this.startedAt = startedAt;
        for (var cost : job.cost().entries()) {
            if (job.essentia().amountOf(cost.aspect()) < cost.amount()) drawn.add(cost.aspect());
        }
    }

    public boolean matches(InfusionCraftJob current) {
        return current == job;
    }

    public void drain(ServerLevel level, EssentiaSources finder) {
        long now = level.getGameTime();
        if (draining || now < retryAt) return;
        draining = true;
        try {
            if (sortedAt != now) prepareSources(level, finder, now);
            int budget = UNITS_PER_CYCLE;
            for (var entry : job.essentia().entries()) {
                int needed = entry.amount();
                for (var candidate : candidates) {
                    var cache = candidate.cache();
                    BlockPos pos = cache.pos();
                    while (needed > 0 && cache.getCapability() instanceof IAspectSource source && !source.isBlocked()) {
                        int taken = take(source, entry.aspect(), Math.min(needed, budget));
                        if (taken == 0) break;
                        job.setEssentia(job.essentia().reduce(entry.aspect(), taken));
                        needed -= taken;
                        budget -= taken;
                        var entity = level.getBlockEntity(pos);
                        if (entity != null) entity.setChanged();
                        if (matrix.isRemoved() || !matrix.isCrafting()) return;
                        if (drawn.add(entry.aspect())) {
                            Vec3 from = Vec3.atCenterOf(pos).add(source.drainEffectOffset());
                            BlockPos owner = matrix.getBlockPos();
                            LevelSpaces.sendToTrackingPlayers(level, owner,
                                    new MatrixFlowPayload(owner, startedAt, from, entry.aspect()));
                        }
                        if (budget == 0) return;
                    }
                    if (needed == 0) break;
                }
            }
            if (!job.essentia().isEmpty()) {
                retryAt = now + RETRY_TICKS;
                if (retryAt >= rescanAt) sources = null;
            }
        } finally {
            draining = false;
        }
    }

    private void prepareSources(ServerLevel level, EssentiaSources finder, long now) {
        if (sources == null) {
            var positions = ((EssentiaSourcesAccessor) (Object) finder).arcaneTerminus$scan(level);
            sources = new ArrayList<>(positions.size());
            for (BlockPos pos : positions) {
                sources.add(BlockCapabilityCache.create(AspectCapabilities.CONTAINER, level, pos, null));
            }
            rescanAt = now + RESCAN_TICKS;
        }
        sortedAt = now;
        candidates.clear();
        BlockPos owner = matrix.getBlockPos();
        for (var cache : sources) {
            BlockPos pos = cache.pos();
            if (LoadedChunks.contains(level, pos) && LevelSpaces.withinCube(level, owner, pos, 12)
                    && cache.getCapability() instanceof IAspectSource source && !source.isBlocked()) {
                candidates.add(new Candidate(cache, source.getSourcePriority(), LevelSpaces.distanceSqr(level, owner, pos)));
            }
        }
        candidates.sort(Comparator.comparingInt(Candidate::priority).reversed().thenComparingDouble(Candidate::distance));
    }

    private static int take(IAspectSource source, Holder<IAspect> aspect, int requested) {
        // Mirrors expose no local stock and accept only single-unit draws.
        int batch = Math.min(requested, Math.max(1, source.amountOf(aspect)));
        if (source.drain(aspect, batch)) return batch;
        return batch > 1 && source.drain(aspect, 1) ? 1 : 0;
    }

    private record Candidate(BlockCapabilityCache<IAspectContainer, Direction> cache, int priority, double distance) {}
}
