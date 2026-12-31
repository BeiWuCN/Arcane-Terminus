package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.registry.ATAspects;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.essentia.BlockEntityCentrifuge;
import net.minecraft.core.Holder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityCentrifuge.class)
public abstract class BlockEntityCentrifugeMixin {
    @Inject(method = "isCompound", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$preventInfinityRecovery(Holder<IAspect> aspect,
                                                               CallbackInfoReturnable<Boolean> cir) {
        if (aspect != null && aspect.value().components().stream().anyMatch(component ->
                component.is(ATAspects.INFINITAS) || component.is(ATAspects.TERMINUS))) {
            cir.setReturnValue(false);
        }
    }
}
