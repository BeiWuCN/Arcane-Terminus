package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.client.model.GauntletModels;
import com.beiwu.arcaneterminus.compat.gauntlet.GauntletTier;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.bocha.castersgauntlet.client.PulsingFocusRenderer", remap = false)
abstract class GauntletModelMixin {
    @ModifyExpressionValue(method = "drawGauntlet", at = @At(value = "FIELD",
            target = "Lcom/bocha/castersgauntlet/client/PulsingFocusRenderer;GAUNTLET_MODEL:Lnet/minecraft/client/resources/model/ModelResourceLocation;"))
    private static ModelResourceLocation arcaneTerminus$model(ModelResourceLocation original,
                                                              @Local(argsOnly = true) ItemStack stack) {
        var tier = GauntletTier.of(stack);
        return tier == null ? original : GauntletModels.location(tier);
    }
}
