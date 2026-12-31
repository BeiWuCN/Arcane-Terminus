package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.NeutroniumCrucibleBlock;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATDataComponents;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.content.blockentity.AbstractSyncedBlockEntity;
import com.leclowndu93150.thaumaturge.content.crucible.BlockEntityCrucible;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityCrucible.class)
public abstract class NeutroniumCrucibleMixin extends AbstractSyncedBlockEntity implements NeutroniumCrucibleBlock.Contents {
    @Shadow private AspectList aspects;
    @Shadow private short heat;

    protected NeutroniumCrucibleMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        if (arcaneTerminus$isNeutronium() && !aspects.isEmpty()) {
            builder.set(ATDataComponents.CRUCIBLE_CONTENTS.get(), aspects);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        if (arcaneTerminus$isNeutronium()) {
            aspects = input.getOrDefault(ATDataComponents.CRUCIBLE_CONTENTS.get(), aspects);
        }
    }

    @Override
    public void arcaneTerminus$clearAspects() {
        aspects = AspectList.EMPTY;
    }

    @ModifyExpressionValue(method = {"getFluidHeight", "sendEffects"}, at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/api/aspect/AspectList;totalAmount()I"))
    private int arcaneTerminus$visibleFill(int amount) {
        return arcaneTerminus$isNeutronium() ? Math.min(amount, BlockEntityCrucible.MAX_ASPECT) : amount;
    }

    @Inject(method = {"spillRandom", "spillOverflow", "spillRemnants"}, at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$keepAspects(CallbackInfo ci) {
        if (arcaneTerminus$isNeutronium()) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void arcaneTerminus$refill(CallbackInfo ci) {
        if (!(level instanceof ServerLevel server) || !arcaneTerminus$isNeutronium()) return;
        var tank = ((BlockEntityCrucible) (Object) this).getTank();
        if (tank.getFluidAmount() < tank.getCapacity()) {
            tank.fill(new FluidStack(Fluids.WATER, tank.getCapacity()), FluidAction.EXECUTE);
        }
        if (heat < 200 && !tank.isEmpty()) {
            heat = 200;
            setChanged();
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean arcaneTerminus$useInternalHeat(boolean heated) {
        return heated || arcaneTerminus$isNeutronium();
    }

    @Unique
    private boolean arcaneTerminus$isNeutronium() {
        return getBlockState().is(ATBlocks.NEUTRONIUM_CRUCIBLE.get());
    }
}
