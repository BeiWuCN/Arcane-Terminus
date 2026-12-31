package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.InfinityChargerBlock;
import com.leclowndu93150.thaumaturge.api.transaction.TransactionContext;
import com.leclowndu93150.thaumaturge.content.workbench.BlockEntityArcaneWorkbench;
import com.leclowndu93150.thaumaturge.content.workbench.WorkbenchPayment;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorkbenchPayment.class)
abstract class ChargerPaymentMixin {
    @WrapOperation(method = "payAura", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/workbench/BlockEntityArcaneWorkbench;spendAura(ILcom/leclowndu93150/thaumaturge/api/transaction/TransactionContext;)Z"))
    private static boolean arcaneTerminus$charge(BlockEntityArcaneWorkbench bench, int cost, TransactionContext transaction,
                                                  Operation<Boolean> original, @Local(argsOnly = true) ServerPlayer player) {
        int limit = InfinityChargerBlock.playerLimit(bench, player);
        return limit >= 0 ? cost <= limit : original.call(bench, cost, transaction);
    }
}
