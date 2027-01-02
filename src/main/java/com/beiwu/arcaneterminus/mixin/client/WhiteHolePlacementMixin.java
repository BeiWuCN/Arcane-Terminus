package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.block.IridescentWhiteHoleBlock;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
abstract class WhiteHolePlacementMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$placeOutsideCore(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
                                                 CallbackInfoReturnable<InteractionResult> callback) {
        var stack = player.getItemInHand(hand);
        var level = player.level();
        var center = hit.getBlockPos();
        if (!(stack.getItem() instanceof BlockItem)
                || !(level.getBlockState(center).getBlock() instanceof IridescentWhiteHoleBlock)) return;

        // The outer face is 1.5 blocks from the center, outside the server's hit packet tolerance.
        var face = hit.getDirection();
        var point = hit.getLocation();
        var cell = BlockPos.containing(point);
        var target = new BlockPos(
                face.getStepX() == 0 ? Math.clamp(cell.getX(), center.getX() - 1, center.getX() + 1) : center.getX() + face.getStepX() * 2,
                face.getStepY() == 0 ? Math.clamp(cell.getY(), center.getY() - 1, center.getY() + 1) : center.getY() + face.getStepY() * 2,
                face.getStepZ() == 0 ? Math.clamp(cell.getZ(), center.getZ() - 1, center.getZ() + 1) : center.getZ() + face.getStepZ() * 2);
        var placement = new BlockHitResult(point, face, target, false);
        if (hit.isInside() || !level.isInWorldBounds(target) || !level.hasChunkAt(target)
                || !level.getBlockState(target).canBeReplaced(new BlockPlaceContext(player, hand, stack, placement))) {
            callback.setReturnValue(InteractionResult.FAIL);
            return;
        }
        callback.setReturnValue(((MultiPlayerGameMode) (Object) this).useItemOn(player, hand, placement));
    }
}
