package com.beiwu.arcaneterminus.item;

import com.beiwu.arcaneterminus.registry.ATBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

import static net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;

public final class MyriadThaumatoriumItem extends BlockItem {
    public MyriadThaumatoriumItem(Properties properties) {
        super(ATBlocks.MYRIAD_THAUMATORIUM.get(), properties);
    }

    @Override
    protected @Nullable BlockState getPlacementState(BlockPlaceContext context) {
        var player = context.getPlayer();
        var level = context.getLevel();
        var above = context.getClickedPos().above();
        if (player == null || !player.isCreative() || !level.isInWorldBounds(above)
                || !level.isLoaded(above) || !level.getBlockState(above).canBeReplaced()
                || !level.mayInteract(player, above)
                || !player.mayUseItemAt(above, context.getClickedFace(), context.getItemInHand())) return null;

        var base = getBlock().defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        return canPlace(context, base) && level.isUnobstructed(crown(base), above, CollisionContext.of(player)) ? base : null;
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var previous = level.getBlockState(pos);
        if (!super.placeBlock(context, state)) return false;
        if (level.getBlockState(pos.above()).canBeReplaced() && level.setBlock(pos.above(), crown(state), 11)) return true;
        if (level.getBlockState(pos).is(getBlock())) level.setBlock(pos, previous, 11);
        return false;
    }

    private static BlockState crown(BlockState base) {
        return ATBlocks.MYRIAD_THAUMATORIUM_TOP.get().defaultBlockState().setValue(FACING, base.getValue(FACING));
    }
}
