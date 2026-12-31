package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.config.ATServerConfigs;
import com.beiwu.arcaneterminus.menu.CosmicNeutroniumEssentiaSmelteryMenu;
import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.leclowndu93150.thaumaturge.api.aspect.AspectIndexAccess;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntityAlembic;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntitySmelter;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockSmelter;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockSmelterAux;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.SmelterGauge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class CosmicNeutroniumEssentiaSmelteryBlockEntity extends BlockEntitySmelter {
    private static final int GAUGE_FULL_AT = 256;

    public CosmicNeutroniumEssentiaSmelteryBlockEntity(BlockPos pos, BlockState state) {
        super(ATBlockEntities.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY.get(), pos, state);
    }

    @Override
    public float essentiaYield() {
        return 1.0F;
    }

    public void cosmicTick() {
        if (level == null || level.isClientSide) {
            return;
        }
        boolean smelted = smeltInstantly();
        if (getBlockState().getValue(BlockSmelter.LIT) != smelted) {
            level.setBlock(getBlockPos(), getBlockState().setValue(BlockSmelter.LIT, smelted), 3);
        }
        pushToAlembics();
    }

    private boolean smeltInstantly() {
        ItemStackHandler inv = itemSlots();
        ItemStack input = inv.getStackInSlot(0);
        if (input.isEmpty()) {
            return false;
        }
        AspectList itemAspects = AspectIndexAccess.index().of(input);
        if (itemAspects.isEmpty()) {
            return false;
        }
        long pointsPerItem = 0;
        for (AspectInstance instance : itemAspects.entries()) {
            pointsPerItem += instance.amount();
        }
        if (pointsPerItem <= 0) {
            return false;
        }

        // The upstream stock and its serialized counts use signed integers.
        int batch = Math.min(input.getCount(), ATServerConfigs.SMELTERY_BATCH.getAsInt());
        int count = (int) Math.min(batch, (Integer.MAX_VALUE - (long) vis) / pointsPerItem);
        if (count <= 0) {
            return false;
        }
        for (AspectInstance instance : itemAspects.entries()) {
            essentiaStock = essentiaStock.add(instance.aspect(), instance.amount() * count);
        }
        vis = essentiaStock.totalAmount();
        inv.extractItem(0, count, false);
        setChangedAndSync();
        return true;
    }

    @Override
    public int scaled(SmelterGauge gauge, int size) {
        if (gauge == SmelterGauge.ESSENTIA) {
            return (int) ((long) Math.min(vis, GAUGE_FULL_AT) * size / GAUGE_FULL_AT);
        }
        return super.scaled(gauge, size);
    }

    private void pushToAlembics() {
        if (essentiaStock.isEmpty()) {
            return;
        }
        tryPush(getBlockPos());
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (getBlockState().getValue(BlockSmelter.FACING) != dir) {
                BlockPos pos = getBlockPos().relative(dir);
                if (level == null || !level.isLoaded(pos)) continue;
                BlockState state = level.getBlockState(pos);
                if (state.getBlock() instanceof BlockSmelterAux
                        && state.getValue(BlockStateProperties.HORIZONTAL_FACING) == dir.getOpposite()) {
                    tryPush(pos);
                }
            }
        }
    }

    private void tryPush(BlockPos outputPos) {
        int limit = ATServerConfigs.SMELTERY_TRANSFER.getAsInt();
        for (AspectInstance instance : essentiaStock.entries()) {
            if (instance.amount() <= 0) continue;
            int moved = pushToAlembic(outputPos, instance.aspect(), Math.min(instance.amount(), limit));
            if (moved > 0) {
                takeAspect(instance.aspect(), moved);
                return;
            }
        }
    }

    private int pushToAlembic(BlockPos outputPos, Holder<IAspect> aspect, int requested) {
        BlockEntityAlembic empty = null;
        for (int deep = 1; level != null; deep++) {
            BlockEntity be = level.getBlockEntity(outputPos.above(deep));
            if (!(be instanceof BlockEntityAlembic alembic)) break;
            if (alembic.amount() == 0) {
                if (empty == null && alembic.accepts(aspect)) empty = alembic;
            } else if (Objects.equals(alembic.aspectKey(), aspect.getKey())) {
                int moved = requested - alembic.fill(aspect, requested);
                if (moved > 0) return moved;
            }
        }
        return empty == null ? 0 : requested - empty.fill(aspect, requested);
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new CosmicNeutroniumEssentiaSmelteryMenu(i, inventory, this);
    }
}
