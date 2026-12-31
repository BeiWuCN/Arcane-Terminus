package com.beiwu.arcaneterminus.client.render;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.client.particle.ParticleSheet;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.function.Predicate;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public record GlowParticleLayer(ParticleRenderType original, ResourceLocation texture, ParticleSheet.Mode mode)
        implements ParticleRenderType {
    private static boolean pending;
    private static boolean drawing;

    public static Predicate<ParticleRenderType> filter(Predicate<ParticleRenderType> original) {
        if (drawing || WorldGlowPass.shader() == null || !IrisCompat.shadersActive()) return original;
        if (IrisCompat.isShadowPass()) return layer -> !(layer instanceof GlowParticleLayer) && original.test(layer);
        return layer -> {
            if (layer instanceof GlowParticleLayer) {
                pending = true;
                return false;
            }
            return original.test(layer);
        };
    }

    @Override
    public BufferBuilder begin(Tesselator tessellator, TextureManager textures) {
        if (!drawing) return original.begin(tessellator, textures);
        var shader = WorldGlowPass.shader();
        RenderSystem.setShader(() -> shader);
        shader.setSampler("GlowTexture", textures.getTexture(texture));
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        if (mode == ParticleSheet.Mode.ADDITIVE_NO_DEPTH) RenderSystem.disableDepthTest();
        else RenderSystem.enableDepthTest();
        RenderSystem.depthMask(mode == ParticleSheet.Mode.ADDITIVE);
        return tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
    }

    @SubscribeEvent
    public static void afterLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || !pending) return;
        pending = false;
        var mc = Minecraft.getInstance();
        var shader = WorldGlowPass.shader();
        if (shader == null || mc.level == null || IrisCompat.isShadowPass()) return;
        var previous = RenderSystem.getShader();
        mc.getMainRenderTarget().bindWrite(false);
        shader.safeGetUniform("WorldTransform").set(new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix()));
        shader.safeGetUniform("MatrixMaterial").set(0);
        drawing = true;
        try {
            mc.particleEngine.render(mc.gameRenderer.lightTexture(), event.getCamera(),
                    event.getPartialTick().getGameTimeDeltaPartialTick(false), event.getFrustum(), GlowParticleLayer.class::isInstance);
        } finally {
            drawing = false;
            RenderSystem.setShader(() -> previous);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }
}
