package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.InfinityChargerBlock;
import com.leclowndu93150.thaumaturge.content.workbench.BlockEntityArcaneWorkbench;
import com.leclowndu93150.thaumaturge.content.workbench.MenuArcaneWorkbench;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MenuArcaneWorkbench.class)
abstract class ChargerMenuMixin {
    @Shadow @Final private Player player;

    @WrapOperation(method = "broadcastChanges", at = @At(value = "FIELD",
            target = "Lcom/leclowndu93150/thaumaturge/content/workbench/BlockEntityArcaneWorkbench;auraVis:I"))
    private int arcaneTerminus$displayLimit(BlockEntityArcaneWorkbench bench, Operation<Integer> original) {
        if (player instanceof ServerPlayer viewer) {
            int limit = InfinityChargerBlock.playerLimit(bench, viewer);
            if (limit >= 0) {
                var level = viewer.serverLevel();
                var pos = bench.getBlockPos().above();
                var charger = level.getBlockState(pos).getBlock();
                if (!level.getBlockTicks().hasScheduledTick(pos, charger)) level.scheduleTick(pos, charger, 10);
                return limit;
            }
        }
        return original.call(bench);
    }
}
