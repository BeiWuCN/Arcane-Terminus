package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.item.PulvisPhilosophorumItem;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerFx;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DustTriggerFx.class)
public abstract class DustTriggerFxMixin {
    @WrapOperation(method = "emitUseBurst", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/effect/Effects;dustSparkleColor(Lnet/minecraft/util/RandomSource;)I"))
    private static int arcaneTerminus$colorDustBurst(RandomSource random, Operation<Integer> original) {
        if (PulvisPhilosophorumItem.hasPrismaticParticles()) {
            return PulvisPhilosophorumItem.prismaticParticleColor(random.nextFloat());
        }
        return original.call(random);
    }
}
