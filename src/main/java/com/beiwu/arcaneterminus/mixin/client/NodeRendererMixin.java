package com.beiwu.arcaneterminus.mixin.client;

import com.leclowndu93150.thaumaturge.client.render.blockentity.NodeRenderState;
import com.leclowndu93150.thaumaturge.client.render.blockentity.NodeRenderer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NodeRenderer.class)
public abstract class NodeRendererMixin {
    @ModifyExpressionValue(method = "forEachLayer", at = @At(value = "FIELD",
            target = "Lcom/leclowndu93150/thaumaturge/client/render/blockentity/NodeRenderState;size:F"))
    private static float arcaneTerminus$layerSize(float size, @Local(argsOnly = true) NodeRenderState state) {
        return state.energized ? size * 0.5F : size;
    }
}
