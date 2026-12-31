package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.item.PulvisPhilosophorumItem;
import com.leclowndu93150.thaumaturge.content.effect.Effects;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Effects.BlockSparkles.class)
public abstract class DustBlockSparklesMixin {
    @WrapOperation(method = "send", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/FastColor$ARGB32;colorFromFloat(FFFF)I"))
    private int arcaneTerminus$colorDustBlockSparkles(float alpha, float red, float green, float blue,
                                                       Operation<Integer> original) {
        if (!PulvisPhilosophorumItem.hasPrismaticParticles()) {
            return original.call(alpha, red, green, blue);
        }
        // Recover Thaumaturge's gold-to-cream interpolation without consuming another random value.
        float shade = Mth.clamp((blue - 0.12F) / (0.84F - 0.12F), 0.0F, 1.0F);
        return PulvisPhilosophorumItem.prismaticParticleColor(shade);
    }
}
