package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.client.render.MatrixEssentiaFlow;
import com.leclowndu93150.thaumaturge.client.effect.instance.EssentiaStreamInstance;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EssentiaStreamInstance.class)
public abstract class EssentiaStreamNoBubbleMixin {
    @WrapWithCondition(
            method = {"onDissolve", "afterStep"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/leclowndu93150/thaumaturge/client/effect/ClientEffects;essentiaDrop(Lnet/minecraft/world/level/Level;DDDFFFF)V"))
    private boolean arcaneTerminus$allowBubbles(
            Level level, double x, double y, double z, float r, float g, float b, float alpha) {
        return !MatrixEssentiaFlow.isAdvancing((EssentiaStreamInstance) (Object) this);
    }
}
