package com.beiwu.arcaneterminus.client.render.blackhole;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class PrismWorldPass {
    @FunctionalInterface
    public interface Geometry {
        void draw(PoseStack pose, VertexConsumer solid, VertexConsumer disk);
    }

    private record Prism(ResourceLocation texture, Vec3 center, Geometry geometry) {}

    private static final List<Prism> QUEUED = new ArrayList<>();
    private static final List<Prism> BEFORE_GLASS = new ArrayList<>();
    private static ShaderInstance shader;

    private PrismWorldPass() {}

    public static boolean enqueue(PrismBlackHoleRenderer renderer, Vec3 center, float core, float disk,
                                  float thickness, int overlay, boolean volumes) {
        // Keep the event horizon and disk out of the scene sampled by the gravitational lens.
        if (shader == null) return false;
        if (IrisCompat.isShadowPass()) return true;
        var queue = renderer == PrismBlackHoleRenderer.ORIGIN_WHITE_HOLE ? BEFORE_GLASS : QUEUED;
        queue.add(new Prism(InventoryMenu.BLOCK_ATLAS, center, (pose, shell, arms) -> {
            RenderType shellType = RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS);
            renderer.render(pose.last(), type -> type == shellType ? shell : arms, core, disk, thickness, overlay, volumes);
        }));
        return true;
    }

    public static boolean enqueue(ResourceLocation texture, Vec3 center, Geometry geometry) {
        if (!IrisCompat.shadersActive() || shader == null) {
            return false;
        }
        if (!IrisCompat.isShadowPass()) {
            QUEUED.add(new Prism(texture, center, geometry));
        }
        return true;
    }

    @EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
    public static final class Shaders {
        @SubscribeEvent
        public static void register(RegisterShadersEvent event) throws IOException {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ArcaneTerminus.identifier("prism_world"), DefaultVertexFormat.NEW_ENTITY), loaded -> shader = loaded);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void afterLevel(RenderLevelStageEvent event) {
        List<Prism> batch;
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) batch = BEFORE_GLASS;
        else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) batch = QUEUED;
        else return;
        if (batch.isEmpty()) return;
        var previous = RenderSystem.getShader();
        try (ByteBufferBuilder shellStorage = new ByteBufferBuilder(4096);
             ByteBufferBuilder diskStorage = new ByteBufferBuilder(16384)) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getMainRenderTarget().bindWrite(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.setShader(() -> shader);
            Matrix4f viewProjection = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix());
            Vec3 camera = event.getCamera().getPosition();
            PoseStack localPose = new PoseStack();

            for (Prism prism : batch) {
                shader.setSampler("PrismAtlas", minecraft.getTextureManager().getTexture(prism.texture()));
                Vec3 offset = prism.center().subtract(camera);
                shader.safeGetUniform("PrismTransform").set(new Matrix4f(viewProjection)
                        .translate((float) offset.x, (float) offset.y, (float) offset.z));
                BufferBuilder shell = new BufferBuilder(shellStorage, VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
                BufferBuilder disk = new BufferBuilder(diskStorage, VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
                localPose.pushPose();
                prism.geometry().draw(localPose, shell, disk);
                localPose.popPose();
                RenderSystem.enableCull();
                draw(shell);
                RenderSystem.disableCull();
                draw(disk);
            }
        } finally {
            batch.clear();
            RenderSystem.enableCull();
            RenderSystem.setShader(() -> previous);
        }
    }

    private static void draw(BufferBuilder vertices) {
        MeshData mesh = vertices.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }
    }
}
