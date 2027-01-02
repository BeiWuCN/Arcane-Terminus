package com.beiwu.arcaneterminus.client.render.blackhole;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Set;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class StellarVolumeRenderer {
    public static final float WHITE_HOLE_RADIUS = 4.5F;
    private static final ResourceLocation EJECTA = ArcaneTerminus.identifier("textures/effect/stellar_ejecta.png");
    private record Volume(Vec3 center, float radius, float time, boolean supernova, boolean halo, boolean lighting) {}
    private static final Set<Volume> QUEUED = new LinkedHashSet<>();
    private static final Set<com.beiwu.arcaneterminus.block.IridescentWhiteHoleBlockEntity> WHITE_HOLES = new LinkedHashSet<>();
    static { com.beiwu.arcaneterminus.block.IridescentWhiteHoleBlockEntity.clientTracker = WHITE_HOLES::add; }
    private static ShaderInstance cloud, light;

    private StellarVolumeRenderer() {}

    public static void supernova(Vec3 center, float time) {
        if (cloud == null || IrisCompat.isShadowPass()) return;
        float spread = 1 - (1 - time) * (1 - time) * (1 - time);
        QUEUED.add(new Volume(center, 0.045F + 0.62F * spread, time, true, false, false));
    }

    public static void whiteHole(Vec3 center, float scale, boolean halo, boolean lighting) {
        if (light != null && !IrisCompat.isShadowPass()) QUEUED.add(new Volume(center, WHITE_HOLE_RADIUS * scale, 0, false, halo, lighting));
    }

    @EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
    public static final class Shaders {
        @SubscribeEvent
        public static void register(RegisterShadersEvent event) throws IOException {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ArcaneTerminus.identifier("stellar_ejecta"),
                    DefaultVertexFormat.POSITION_TEX), shader -> cloud = shader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ArcaneTerminus.identifier("white_hole_radiance"),
                    DefaultVertexFormat.POSITION_TEX), shader -> light = shader);
        }
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        QUEUED.clear();
        WHITE_HOLES.clear();
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void afterLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && !WHITE_HOLES.isEmpty() && !IrisCompat.isShadowPass()) {
            boolean halo = com.beiwu.arcaneterminus.config.ATClientConfigs.WHITE_HOLE_HALO.getAsBoolean();
            boolean lighting = com.beiwu.arcaneterminus.config.ATClientConfigs.WHITE_HOLE_LIGHT.getAsBoolean();
            Vec3 camera = event.getCamera().getPosition();
            var it = WHITE_HOLES.iterator();
            while (it.hasNext()) {
                var hole = it.next();
                if (hole.isRemoved() || hole.getLevel() != minecraft.level) { it.remove(); continue; }
                boolean enlarged = com.beiwu.arcaneterminus.network.WhiteHoleSightPayload.isRaised(minecraft.level, hole.getBlockPos());
                if ((halo || (enlarged && lighting)) && new net.minecraft.world.level.ChunkPos(hole.getBlockPos()).getChessboardDistance(net.minecraft.core.SectionPos.blockToSectionCoord(camera.x), net.minecraft.core.SectionPos.blockToSectionCoord(camera.z)) <= com.beiwu.arcaneterminus.config.ATClientConfigs.WHITE_HOLE_VIEW_CHUNKS.getAsInt()) {
                    float scale = enlarged ? hole.settings().scale() : com.beiwu.arcaneterminus.network.WhiteHoleSightPayload.BASE_SCALE;
                    double lift = enlarged ? com.beiwu.arcaneterminus.network.WhiteHoleSightPayload.lift(scale, hole.settings().clearance()) : 0;
                    whiteHole(hole.getBlockPos().getCenter().add(0, lift, 0), scale, halo, enlarged && lighting);
                }
            }
        }
        if (QUEUED.isEmpty()) return;
        var main = minecraft.getMainRenderTarget();
        var previous = RenderSystem.getShader();
        try {
            if (minecraft.level == null) return;
            OriginBlackHoleRenderer.bindColor(main);
            Matrix4f transform = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix());
            Matrix4f inverse = new Matrix4f(transform).invert();
            float ticks = minecraft.level.getGameTime() % 120 + event.getPartialTick().getGameTimeDeltaPartialTick(false);
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
            for (var volume : QUEUED) {
                Vec3 offset = volume.center().subtract(event.getCamera().getPosition());
                int[] bounds = offset.lengthSqr() <= volume.radius() * volume.radius() * 4.0 ? new int[]{0, 0, main.width, main.height} : OriginBlackHoleRenderer.bounds(offset, volume.radius(), transform, main);
                if (bounds == null) continue;
                ShaderInstance shader = volume.supernova() ? cloud : light;
                if (volume.supernova()) shader.setSampler("Ejecta", minecraft.getTextureManager().getTexture(EJECTA));
                else {
                    shader.safeGetUniform("BaseRadius").set(WHITE_HOLE_RADIUS);
                    shader.safeGetUniform("HaloEnabled").set(volume.halo() ? 1F : 0F);
                    shader.safeGetUniform("LightingEnabled").set(volume.lighting() ? 1F : 0F);
                }
                shader.setSampler("SceneDepth", main.getDepthTextureId());
                shader.safeGetUniform("InverseViewProjection").set(inverse);
                shader.safeGetUniform("Volume").set((float) offset.x, (float) offset.y, (float) offset.z, volume.radius());
                shader.safeGetUniform("Phase").set(volume.supernova() ? volume.time() : ticks * (float) (Math.TAU / 120));
                RenderSystem.enableScissor(bounds[0], bounds[1], bounds[2], bounds[3]);
                OriginBlackHoleRenderer.quad(shader);
                RenderSystem.disableScissor();
            }
        } finally {
            QUEUED.clear();
            RenderSystem.disableScissor();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.setShader(() -> previous);
            main.bindWrite(true);
        }
    }
}
