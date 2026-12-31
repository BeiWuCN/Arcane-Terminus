package com.beiwu.arcaneterminus.item;

import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class InfinitusCollectorItem extends BlockItem {
    public InfinitusCollectorItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected @Nullable BlockState getPlacementState(BlockPlaceContext context) {
        if (context.getLevel().getBlockEntity(context.getClickedPos()) instanceof BlockEntityNode) {
            return null;
        }
        return super.getPlacementState(context);
    }
}
