package com.beiwu.arcaneterminus.block;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaCapabilities;
import com.leclowndu93150.thaumaturge.content.essentia.flow.EssentiaFlowHandler;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.work.AdjacentEssentiaDraw;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.work.NeighbourRing;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.work.RequirementTracker;
import com.leclowndu93150.thaumaturge.content.essentia.tube.BlockEntityTube;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

public final class MyriadEssentiaDraw {
    private final NeighbourRing ring = new NeighbourRing();
    private int nextFace;
    private boolean drawing;

    public boolean fill(ServerLevel level, BlockPos pos, Direction front, AspectList needs, RequirementTracker tracker) {
        if (drawing) return false;
        drawing = true;
        try {
            int start = nextFace;
            boolean changed = false;
            for (int i = 0; i < ring.slots(); i++) {
                int slot = (start + i) % ring.slots();
                if (!ring.aim(pos, front, slot) || ring.pos().equals(pos.above()) || !level.isLoaded(ring.pos())) continue;
                var source = ring.pos().immutable();
                var face = ring.side().getOpposite();
                boolean supplied = draw(level, source, face, needs, tracker);
                // A jar opens upwards. Only a plain, open elbow can join it to a horizontal port.
                if (tracker.firstUnmet() != null && face.getAxis().isHorizontal()
                        && level.getBlockState(source).is(TTBlocks.TUBE.get())
                        && level.getBlockEntity(source) instanceof BlockEntityTube tube
                        && tube.ventingTicks() == 0 && tube.receivesOn(Direction.DOWN) && tube.releasesOn(face)
                        && tube.heldAmount(face) == 0 && tube.pull(face).strength() < AdjacentEssentiaDraw.DRAW_SUCTION
                        && level.isLoaded(source.below())) {
                    supplied |= draw(level, source.below(), Direction.UP, needs, tracker);
                }
                if (supplied) {
                    changed = true;
                    nextFace = (slot + 1) % ring.slots();
                    if (tracker.firstUnmet() == null) break;
                }
            }
            return changed;
        } finally {
            drawing = false;
        }
    }

    private static boolean draw(ServerLevel level, BlockPos pos, Direction face, AspectList needs, RequirementTracker tracker) {
        var conduit = EssentiaFlowHandler.conduit(level, pos, face);
        if (conduit != null && (!conduit.releasesOn(face)
                || conduit.pull(face).strength() >= AdjacentEssentiaDraw.DRAW_SUCTION
                || conduit.pullThreshold() > AdjacentEssentiaDraw.DRAW_SUCTION)) return false;
        var storage = level.getCapability(EssentiaCapabilities.STORAGE, pos, face);
        if (storage == null && (conduit == null || conduit.heldAmount(face) <= 0)) return false;
        boolean changed = false;
        for (var need : needs.entries()) {
            int wanted = tracker.shortfall(need.aspect());
            if (wanted == 0) continue;
            int drawn = storage != null ? storage.extract(need.aspect(), wanted, false)
                    : conduit.extract(need.aspect(), wanted, face, false);
            if (drawn > 0) changed |= tracker.accept(need.aspect(), drawn) > 0;
        }
        return changed;
    }
}
