package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.client.render.GlowParticleLayer;
import com.leclowndu93150.thaumaturge.client.particle.ParticleSheet;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ParticleSheet.class)
abstract class ParticleSheetMixin {
    @ModifyReturnValue(method = "build", at = @At("RETURN"))
    private ParticleRenderType arcaneTerminus$markGlow(ParticleRenderType layer, ParticleSheet.Mode mode) {
        return switch (mode) {
            case ADDITIVE, ADDITIVE_SOFT, ADDITIVE_NO_DEPTH ->
                    new GlowParticleLayer(layer, ((ParticleSheet) (Object) this).texture(), mode);
            default -> layer;
        };
    }
}
