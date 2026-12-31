package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.mojang.serialization.MapCodec;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import committee.nova.mods.avaritia.common.block.chest.InfinityChestBlock;
import committee.nova.mods.avaritia.common.tile.InfinityChestTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

public final class DevourerChestBlock extends InfinityChestBlock {
    private static final MapCodec<DevourerChestBlock> CODEC = simpleCodec(DevourerChestBlock::new);

    public DevourerChestBlock(Properties properties) {
        super(properties);
    }

    @Override protected MapCodec<DevourerChestBlock> codec() { return CODEC; }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                               Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof ItemWand)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof DevourerChestBlockEntity chest)
                || !chest.configure(player, DevourerChestBlockEntity.TOGGLE)) return ItemInteractionResult.FAIL;
        player.displayClientMessage(Component.translatable(chest.enabled()
                ? "message.arcane_terminus.devourer_chest.on" : "message.arcane_terminus.devourer_chest.off"), true);
        return ItemInteractionResult.CONSUME;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new DevourerChestBlockEntity(pos, state); }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ATBlockEntities.DEVOURER_CHEST.get(), level.isClientSide
                ? InfinityChestTile::lidAnimateTick : DevourerChestBlockEntity::tick);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        var stack = ATItems.DEVOURER_CHEST.toStack();
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof DevourerChestBlockEntity chest) {
            chest.saveToItem(stack, params.getLevel().registryAccess());
        }
        return List.of(stack);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !next.is(this) && level.getBlockEntity(pos) instanceof DevourerChestBlockEntity chest) {
            chest.dropLegacyContents();
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof DevourerChestBlockEntity chest && chest.ready()) {
            return Math.min(15, chest.getChest().storageItems.size());
        }
        return 0;
    }
}
