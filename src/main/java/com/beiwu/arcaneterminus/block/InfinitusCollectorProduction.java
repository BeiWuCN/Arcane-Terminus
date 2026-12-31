package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.block.infinituscollector.InfinitusCollectorTier;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;

import java.util.Comparator;
import java.util.List;

final class InfinitusCollectorProduction {
    static final int SPEED_SCALE = 10_000;
    private InfinitusCollectorProduction() {
    }

    static long nodeSpeed(InfinitusCollectorTier tier, List<BlockEntityNode> sources) {
        int perAspect = switch (tier) {
            case COMPACT -> 150;
            case DENSE -> 475;
            default -> 0;
        };
        return SPEED_SCALE + (perAspect == 0 ? 0 : (long) complexity(sources) * perAspect);
    }

    static int complexity(List<BlockEntityNode> sources) {
        return (int) sources.stream().flatMap(node -> node.getAspects().entries().stream())
                .filter(entry -> entry.amount() > 0).map(AspectInstance::aspect).distinct().count();
    }

    static int advanceWithNodes(List<BlockEntityNode> sources, int duration, int progress, int requested, int charges) {
        if (sources.isEmpty()) return 0;
        int limit = Math.min(requested, duration - progress);
        int advanced = 0;
        while (advanced < limit) {
            long before = (long) (progress + advanced) * charges / duration;
            long after = (progress + advanced + 1L) * charges / duration;
            if (before != after && !spendNodeAspect(sources)) break;
            advanced++;
        }
        return advanced;
    }

    private record Charge(BlockEntityNode node, AspectInstance aspect) {}

    private static boolean spendNodeAspect(List<BlockEntityNode> sources) {
        return sources.stream().flatMap(node -> node.getAspects().entries().stream()
                        .filter(entry -> entry.amount() > 0).map(entry -> new Charge(node, entry)))
                .max(Comparator.comparingInt(charge -> charge.aspect().amount()))
                .map(charge -> charge.node().drain(charge.aspect().aspect(), 1))
                .orElse(false);
    }

}
