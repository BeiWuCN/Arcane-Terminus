package com.beiwu.arcaneterminus.block;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import com.leclowndu93150.thaumaturge.content.aura.node.NodeData;
import com.leclowndu93150.thaumaturge.serialization.TTNbt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

final class InfinitusCollectorNodeState {
    @Nullable private NodeData data;
    @Nullable private AspectList remaining;

    @Nullable NodeData data() {
        return data;
    }

    @Nullable AspectList remaining() {
        return remaining;
    }

    void set(NodeData data) {
        this.data = data;
        this.remaining = data.aspects();
    }

    boolean capture(@Nullable BlockEntityNode nearby) {
        if (data != null || nearby == null || NodeAnchorBlockEntity.protects(nearby.getLevel(), nearby.getBlockPos())) return false;
        set(new NodeData(nearby.getNodeType(), Optional.ofNullable(nearby.getNodeModifier()),
                nearby.getAspects(), nearby.getAspectsBase()));
        return true;
    }

    static @Nullable BlockEntityNode findNearby(Level level, BlockPos center) {
        // Preserve the z/y/x iteration order of BlockPos.betweenClosed.
        return nearbyNodes(level, center, 2).stream().min(Comparator
                .comparingInt((BlockEntityNode n) -> n.getBlockPos().getZ())
                .thenComparingInt(n -> n.getBlockPos().getY())
                .thenComparingInt(n -> n.getBlockPos().getX())).orElse(null);
    }

    static List<BlockEntityNode> findSources(Level level, BlockPos center) {
        var nodes = nearbyNodes(level, center, 5);
        nodes.removeIf(node -> node.getAspects().entries().stream().noneMatch(entry -> entry.amount() > 0));
        // Match withinManhattan, including its positive-z-first tie break.
        if (nodes.size() > 1) nodes.sort(Comparator
                .comparingInt((BlockEntityNode n) -> center.distManhattan(n.getBlockPos()))
                .thenComparingInt(n -> n.getBlockPos().getX())
                .thenComparingInt(n -> n.getBlockPos().getY())
                .thenComparingInt(n -> -n.getBlockPos().getZ()));
        return nodes.size() <= 3 ? nodes : nodes.subList(0, 3);
    }

    private static List<BlockEntityNode> nearbyNodes(Level level, BlockPos center, int radius) {
        var nodes = new ArrayList<BlockEntityNode>();
        var bounds = new BoundingBox(center).inflatedBy(radius);
        for (int x = (center.getX() - radius) >> 4; x <= (center.getX() + radius) >> 4; x++) {
            for (int z = (center.getZ() - radius) >> 4; z <= (center.getZ() + radius) >> 4; z++) {
                var chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (var entity : chunk.getBlockEntities().values()) {
                    if (entity instanceof BlockEntityNode node && !node.isRemoved()
                            && bounds.isInside(node.getBlockPos()) && !NodeAnchorBlockEntity.protects(level, node.getBlockPos())) {
                        nodes.add(node);
                    }
                }
            }
        }
        return nodes;
    }

    void load(CompoundTag tag, HolderLookup.Provider registries) {
        data = TTNbt.read(tag, "NodeData", NodeData.CODEC, registries).orElse(null);
        remaining = TTNbt.read(tag, "RemainingAspects", AspectList.CODEC, registries).orElse(null);
    }

    void save(CompoundTag tag, HolderLookup.Provider registries) {
        if (data != null) {
            TTNbt.store(tag, "NodeData", NodeData.CODEC, registries, data);
        }
        if (remaining != null) {
            TTNbt.store(tag, "RemainingAspects", AspectList.CODEC, registries, remaining);
        }
    }
}
