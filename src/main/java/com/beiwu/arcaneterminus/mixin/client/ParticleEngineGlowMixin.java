package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.client.render.GlowParticleLayer;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Predicate;

@Mixin(ParticleEngine.class)
abstract class ParticleEngineGlowMixin {
    @ModifyVariable(method = "render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/culling/Frustum;Ljava/util/function/Predicate;)V",
            at = @At("HEAD"), argsOnly = true)
    private Predicate<ParticleRenderType> arcaneTerminus$deferGlow(Predicate<ParticleRenderType> filter) {
        return GlowParticleLayer.filter(filter);
    }
}
