package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.content.crucible.BlockEntityCrucible;
import com.leclowndu93150.thaumaturge.registry.TTCapabilities;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TTCapabilities.class)
public abstract class CrucibleFluidCapabilityMixin {
    @Inject(method = "lambda$crucible$2", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$keepWaterInternal(BlockEntityCrucible crucible, Direction side,
                                                         CallbackInfoReturnable<IFluidHandler> cir) {
        if (crucible.getBlockState().is(ATBlocks.NEUTRONIUM_CRUCIBLE.get())) {
            cir.setReturnValue(null);
        }
    }
}
