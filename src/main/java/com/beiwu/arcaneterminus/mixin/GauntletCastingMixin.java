package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.compat.gauntlet.GauntletTier;
import com.leclowndu93150.thaumaturge.content.spell.casting.SpellCasting;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = SpellCasting.class, remap = false)
abstract class GauntletCastingMixin {
    @ModifyVariable(method = "startCooldown", at = @At("HEAD"), argsOnly = true)
    private static int arcaneTerminus$cooldown(int ticks, @Local(argsOnly = true) ItemStack wand) {
        var tier = GauntletTier.of(wand);
        return tier == null ? ticks : tier.interval(ticks);
    }

    @ModifyVariable(method = "release", at = @At("HEAD"), argsOnly = true)
    private static int arcaneTerminus$charge(int ticks, @Local(argsOnly = true, ordinal = 0) ItemStack wand) {
        var tier = GauntletTier.of(wand);
        return tier == null ? ticks : tier.charge(ticks);
    }

    // Only shorten the interval check. TT uses the second call to price and scale each pulse.
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lcom/leclowndu93150/thaumaturge/api/spell/SpellSummary;pulseInterval()I"))
    private static int arcaneTerminus$pulse(int ticks, @Local(argsOnly = true, ordinal = 0) ItemStack wand) {
        var tier = GauntletTier.of(wand);
        return tier == null ? ticks : tier.interval(ticks);
    }

    @ModifyVariable(method = "cast", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static float arcaneTerminus$power(float power, @Local(argsOnly = true, ordinal = 0) ItemStack wand) {
        var tier = GauntletTier.of(wand);
        return tier == null ? power : power * tier.power();
    }
}
