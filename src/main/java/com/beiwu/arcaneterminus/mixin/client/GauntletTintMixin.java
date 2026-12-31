package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.compat.gauntlet.GauntletTier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.bocha.castersgauntlet.client.ClientItemModelRegistration", remap = false)
abstract class GauntletTintMixin {
    @Inject(method = "tint", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$materialColor(ItemStack stack, int layer, CallbackInfoReturnable<Integer> result) {
        if (GauntletTier.of(stack) != null) result.setReturnValue(-1);
    }
}
