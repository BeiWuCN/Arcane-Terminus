package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.InfinityChargerBlock;
import com.leclowndu93150.thaumaturge.api.transaction.TransactionContext;
import com.leclowndu93150.thaumaturge.content.workbench.BlockEntityArcaneWorkbench;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityArcaneWorkbench.class)
public abstract class BlockEntityArcaneWorkbenchMixin {
    @Shadow
    public int auraVis;

    @Inject(method = "refreshAura", at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$infiniteAuraOnRefresh(CallbackInfo ci) {
        int available = arcaneTerminus$available();
        if (available >= 0) {
            auraVis = available;
            ci.cancel();
        }
    }

    @Inject(method = "spendAura(ILcom/leclowndu93150/thaumaturge/api/transaction/TransactionContext;)Z", at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$noAuraCost(int amount, TransactionContext transaction, CallbackInfoReturnable<Boolean> cir) {
        int available = arcaneTerminus$available();
        if (available >= 0) cir.setReturnValue(amount <= available);
    }

    @Unique
    private int arcaneTerminus$available() {
        var self = (BlockEntityArcaneWorkbench) (Object) this;
        if (self.getLevel() instanceof ServerLevel level
                && level.getBlockState(self.getBlockPos().above()).getBlock() instanceof InfinityChargerBlock) {
            return InfinityChargerBlock.availableVis(level, self.getBlockPos());
        }
        return -1;
    }
}
