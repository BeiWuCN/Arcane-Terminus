package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

public final class FurnaceWallBlock extends Block {
    public FurnaceWallBlock(Properties properties) {
        super(properties);
    }

    @Override
    public String getDescriptionId() {
        return ATBlocks.NINE_REALMS_FURNACE.get().getDescriptionId();
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        return ATItems.NINE_REALMS_FURNACE.toStack();
    }
}
