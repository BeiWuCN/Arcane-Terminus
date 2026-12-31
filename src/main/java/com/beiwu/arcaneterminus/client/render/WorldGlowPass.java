package com.beiwu.arcaneterminus.client.render;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.function.BiConsumer;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class WorldGlowPass {
    private record Draw(ResourceLocation texture, boolean matrix, float prismTime, BiConsumer<VertexConsumer, Camera> geometry) {}
    private static final ArrayDeque<Draw> QUEUED = new ArrayDeque<>();
    private static ShaderInstance shader;

    private WorldGlowPass() {}

    static ShaderInstance shader() {
        return shader;
    }

    public static boolean isAvailable(boolean matrix) {
        return shader != null && (matrix || IrisCompat.shadersActive());
    }

    public static boolean enqueue(ResourceLocation texture, boolean matrix, BiConsumer<VertexConsumer, Camera> geometry) {
        return isAvailable(matrix) && queue(texture, matrix, geometry);
    }

    public static boolean enqueueTrail(ResourceLocation texture, BiConsumer<VertexConsumer, Camera> geometry) {
        return shader != null && queue(texture, false, geometry);
    }

    private static boolean queue(ResourceLocation texture, boolean matrix, BiConsumer<VertexConsumer, Camera> geometry) {
        if (!IrisCompat.isShadowPass()) QUEUED.add(new Draw(texture, matrix, -1, geometry));
        return true;
    }

    static void queuePrism(ResourceLocation texture, float time, BiConsumer<VertexConsumer, Camera> geometry) {
        // The halo crosses the cube centres. Draw it before the opaque faces, including the rear cubes.
        if (!IrisCompat.isShadowPass()) QUEUED.addFirst(new Draw(texture, false, time, geometry));
    }

    @EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
    public static final class Shaders {
        @SubscribeEvent
        public static void register(RegisterShadersEvent event) throws IOException {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ArcaneTerminus.identifier("world_glow"), DefaultVertexFormat.PARTICLE), loaded -> shader = loaded);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void afterLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || QUEUED.isEmpty()) {
            return;
        }
        var previous = RenderSystem.getShader();
        try (ByteBufferBuilder storage = new ByteBufferBuilder(8192)) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getMainRenderTarget().bindWrite(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO,
                    GlStateManager.DestFactor.ONE);
            RenderSystem.setShader(() -> shader);
            shader.safeGetUniform("WorldTransform").set(new Matrix4f(event.getProjectionMatrix())
                    .mul(event.getModelViewMatrix()));
            for (Draw draw : QUEUED) {
                if (draw.matrix()) {
                    RenderSystem.enableCull();
                } else {
                    RenderSystem.disableCull();
                }
                RenderSystem.depthMask(draw.matrix());
                boolean prism = draw.prismTime() >= 0;
                shader.safeGetUniform("MatrixMaterial").set(prism ? 2 : draw.matrix() ? 1 : 0);
                if (prism) shader.safeGetUniform("PrismTime").set(draw.prismTime());
                BufferBuilder vertices = new BufferBuilder(storage, VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
                draw.geometry().accept(vertices, event.getCamera());
                var mesh = vertices.build();
                if (mesh != null) {
                    shader.setSampler("GlowTexture", minecraft.getTextureManager().getTexture(draw.texture()));
                    BufferUploader.drawWithShader(mesh);
                }
            }
        } finally {
            QUEUED.clear();
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(() -> previous);
        }
    }
}
