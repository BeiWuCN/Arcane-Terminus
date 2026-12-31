package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.IridescentWhiteHoleBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class WhiteHoleBlockProtectionMixin {
    @Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z",
            at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$protectWhiteHoleDrops(BlockPos pos, boolean drop, Entity breaker, int recursion,
                                                       CallbackInfoReturnable<Boolean> callback) {
        Level level = (Level) (Object) this;
        if (!level.isClientSide && level.getBlockState(pos).getBlock() instanceof IridescentWhiteHoleBlock) {
            callback.setReturnValue(false);
        }
    }

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
            at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$protectWhiteHole(BlockPos pos, BlockState replacement, int flags, int recursion,
                                                  CallbackInfoReturnable<Boolean> callback) {
        Level level = (Level) (Object) this;
        if (!level.isClientSide && !level.isOutsideBuildHeight(pos)
                && !(replacement.getBlock() instanceof IridescentWhiteHoleBlock)
                && level.getBlockState(pos).getBlock() instanceof IridescentWhiteHoleBlock
                && !IridescentWhiteHoleBlock.isPlayerRemoval(level, pos)) {
            callback.setReturnValue(false);
        }
    }
}
