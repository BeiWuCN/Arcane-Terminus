package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.leclowndu93150.thaumaturge.api.nodes.NodeModifier;
import com.leclowndu93150.thaumaturge.api.nodes.NodeType;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import com.leclowndu93150.thaumaturge.content.blockentity.AbstractSyncedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class NodeAnchorBlockEntity extends AbstractSyncedBlockEntity {
    public static final int MAX_COUNT = 37;
    public int count;

    public NodeAnchorBlockEntity(BlockPos pos, BlockState state) {
        super(ATBlockEntities.NODE_ANCHOR.get(), pos, state);
    }

    private static boolean isEngaged(Level level, BlockPos pos) {
        return level.getBlockEntity(pos.above()) instanceof BlockEntityNode
                || level.getBlockEntity(pos.below()) instanceof BlockEntityNode;
    }

    public static final int DURATION = com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNodeTransducer.CHARGE_TARGET;
    private static final String PROGRESS = "arcane_terminus:anchor_ticks";
    private static final String LAST = "arcane_terminus:anchor_tick";

    private static boolean active(Level level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof NodeAnchorBlock && !level.hasNeighborSignal(pos);
    }

    public static boolean protects(Level level, BlockPos node) {
        return level != null && (active(level, node.below()) || active(level, node.above()));
    }

    public static int progress(BlockEntityNode node) {
        return node.getPersistentData().getInt(PROGRESS);
    }

    private static boolean advance(Level level, BlockPos pos, BlockPos target) {
        if (!(level.getBlockEntity(target) instanceof BlockEntityNode node)) return false;
        var data = node.getPersistentData();
        long tick = level.getGameTime();
        if (data.contains(LAST) && data.getLong(LAST) == tick) return progress(node) == DURATION;
        for (var entry : node.getAspectsBase().entries()) {
            if (entry.amount() > 0 && node.amountOf(entry.aspect()) == 0) {
                node.fill(entry.aspect(), 1);
            }
        }
        int count = progress(node);
        if (count >= DURATION && node.isEnergized() && node.getNodeType() == NodeType.PURE
                && node.getNodeModifier() == NodeModifier.BRIGHT) return true;
        data.putLong(LAST, tick);
        count = Math.min(count + 1, DURATION);
        data.putInt(PROGRESS, count);
        node.setChanged();
        if (count % 10 == 0 && level instanceof net.minecraft.server.level.ServerLevel server) {
            com.leclowndu93150.thaumaturge.content.effect.Effects.arcBolt(server, net.minecraft.world.phys.Vec3.atCenterOf(pos))
                    .to(net.minecraft.world.phys.Vec3.atCenterOf(target)).width(0.06F).send();
        }
        if (count < DURATION) return false;
        node.setNodeType(NodeType.PURE);
        node.setNodeModifier(NodeModifier.BRIGHT);
        node.setEnergized(true);
        node.nodeChange();
        return true;
    }

    static void release(Level level, BlockPos target, boolean broken) {
        if (!(level.getBlockEntity(target) instanceof BlockEntityNode node) || protects(level, target)) return;
        var data = node.getPersistentData();
        if (!data.contains(PROGRESS)) return;
        data.remove(PROGRESS);
        data.remove(LAST);
        node.setChanged();
        if (!node.isEnergized()) return;
        node.setEnergized(false);
        node.setAspects(node.getAspectsBase());
        if (broken) {
            int roll = level.random.nextInt(100);
            if (roll < 4) {
                level.removeBlock(target, false);
                level.explode(null, target.getX() + .5, target.getY() + .5, target.getZ() + .5, 3, Level.ExplosionInteraction.NONE);
                return;
            }
            node.setNodeType(roll < 36 ? NodeType.NORMAL : NodeType.UNSTABLE);
            node.setNodeModifier(roll < 68 ? NodeModifier.FADING : null);
        }
        node.nodeChange();
    }

    public void serverTick(Level level, BlockPos pos) {
        if (level.hasNeighborSignal(pos)) {
            release(level, pos.above(), false);
            release(level, pos.below(), false);
            updateCharge(level, pos, false);
            return;
        }
        boolean above = advance(level, pos, pos.above());
        boolean below = advance(level, pos, pos.below());
        updateCharge(level, pos, above || below);
    }

    private void updateCharge(Level level, BlockPos pos, boolean value) {
        var state = getBlockState();
        if (state.getValue(NodeAnchorBlock.CHARGED) != value) {
            level.setBlock(pos, state.setValue(NodeAnchorBlock.CHARGED, value), 3);
        }
    }

    public void clientTick(Level level, BlockPos pos) {
        if (isEngaged(level, pos)) {
            count = Math.min(MAX_COUNT, count + 1);
        } else if (count > 0) {
            count--;
        }
    }
}
