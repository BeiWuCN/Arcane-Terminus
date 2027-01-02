package com.beiwu.arcaneterminus.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public final class WhiteHoleItem extends BlockItem {
    public WhiteHoleItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        var center = context.getClickedPos().above();
        var shifted = BlockPlaceContext.at(context, center, context.getClickedFace());
        return shifted.getClickedPos().equals(center) && shifted.canPlace() ? shifted : null;
    }
}
