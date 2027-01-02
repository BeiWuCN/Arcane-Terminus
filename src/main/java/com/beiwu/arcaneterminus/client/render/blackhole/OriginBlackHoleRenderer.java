package com.beiwu.arcaneterminus.client.render.blackhole;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.nio.FloatBuffer;
import java.util.LinkedHashSet;
import java.util.Set;

/** World-space ray tracing after the world, before hands and HUD. */
@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class OriginBlackHoleRenderer {
    public static final double CENTER_Y = (1.25 + 10.5) / 32.0;
    private static final float DISK_RADIUS = 0.23F * 1.05F;
    private static final float RS = (float) (0.23 * 0.41 / BlackHoleGeodesics.CRITICAL_IMPACT);
    private static final float INFLUENCE = DISK_RADIUS * 2.0F;
    private static final ResourceLocation COLORS = ArcaneTerminus.identifier("textures/effect/origin_black_hole_colors.png");
    private static final Set<BlockPos> QUEUED = new LinkedHashSet<>();
    private record Lens(Vec3 center, float radius, float strength) {}
    private static final Set<Lens> LENSES = new LinkedHashSet<>();
    private static ShaderInstance holeShader, blurShader, glowShader, lensShader;
    private static RenderTarget sceneCopy, glow, temporary;
    private static int colorFramebuffer;
    private static BlackHoleGeodesics geodesics;
    private static int orbitTexture, cameraTexture;
    private static final float[] cameraRow = new float[BlackHoleGeodesics.WIDTH * 4];

    private OriginBlackHoleRenderer() { }

    public static void enqueueLens(Vec3 center, float radius, float strength) {
        if (lensShader != null && radius > 0 && !IrisCompat.isShadowPass()) {
            LENSES.add(new Lens(center, radius, strength));
        }
    }

    public static boolean enqueue(BlockPos pos) {
        if (holeShader == null || blurShader == null || glowShader == null) return false;
        QUEUED.add(pos.immutable());
        return true;
    }

    @EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
    public static final class Shaders {
        @SubscribeEvent
        public static void register(RegisterShadersEvent event) throws IOException {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ArcaneTerminus.identifier("gravity_lens"),
                    DefaultVertexFormat.POSITION_TEX), shader -> lensShader = shader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ArcaneTerminus.identifier("origin_black_hole"), DefaultVertexFormat.POSITION_TEX), shader -> holeShader = shader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ArcaneTerminus.identifier("origin_glow_blur"), DefaultVertexFormat.POSITION_TEX), shader -> blurShader = shader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ArcaneTerminus.identifier("origin_glow_composite"), DefaultVertexFormat.POSITION_TEX), shader -> glowShader = shader);
        }
    }

    @SubscribeEvent
    public static void afterWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (!LENSES.isEmpty()) {
            try {
                if (minecraft.level != null && lensShader != null) drawLenses(event, minecraft.getMainRenderTarget());
            } finally {
                LENSES.clear();
            }
        }
        if (QUEUED.isEmpty() || minecraft.level == null || holeShader == null) { QUEUED.clear(); return; }
        RenderTarget main = minecraft.getMainRenderTarget();
        ensureTargets(main);
        ensureOrbits();
        Matrix4f view = new Matrix4f(event.getModelViewMatrix());
        Matrix4f projection = new Matrix4f(event.getProjectionMatrix());
        Matrix4f inverseView = new Matrix4f(view).invert();
        Matrix4f inverseProjection = new Matrix4f(projection).invert();
        // Extract the optical center from the full projection. This includes
        // Minecraft's walking bob, sprint/FOV changes and camera roll.
        Vector4f optical = inverseProjection.transform(new Vector4f(0, 0, 1, 0));
        optical.div(optical.w);
        Vector3f opticalOrigin = new Vector3f(optical.x, optical.y, optical.z);
        Vector3f opticalWorld = inverseView.transformPosition(new Vector3f(opticalOrigin));
        Vec3 camera = event.getCamera().getPosition();
        double animationTime = (minecraft.level.getGameTime() + event.getPartialTick().getGameTimeDeltaPartialTick(false)) / 20.0 * 2.0;
        // All time coefficients are integer hundredths; this common period
        // avoids precision jitter in old worlds without creating a loop seam.
        float time = (float) (animationTime % (200.0 * Math.PI));
        glow.setClearColor(0, 0, 0, 0);
        glow.clear(Minecraft.ON_OSX);
        try {
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShaderColor(1, 1, 1, 1);
            for (BlockPos pos : QUEUED) {
                Vec3 center = new Vec3(pos.getX() + 0.5, pos.getY() + CENTER_Y, pos.getZ() + 0.5);
                Vec3 relative = camera.subtract(center);
                Vector3f ro = new Vector3f((float) relative.x, (float) relative.y, (float) relative.z).add(opticalWorld);
                float distance = ro.length();
                if (distance < 0.12F || distance > 48.0F) continue;
                int[] bounds = bounds(center.subtract(camera), INFLUENCE, new Matrix4f(projection).mul(view), main);
                if (bounds == null) continue;
                copyScene(main);
                geodesics.cameraRow(distance / RS, cameraRow);
                upload(cameraTexture, BlackHoleGeodesics.WIDTH, 1, cameraRow, true);
                bindColor(main);
                RenderSystem.disableBlend();
                holeShader.setSampler("SceneColor", sceneCopy.getColorTextureId());
                holeShader.setSampler("SceneDepth", main.getDepthTextureId());
                holeShader.setSampler("Orbits", orbitTexture);
                holeShader.setSampler("CameraOrbit", cameraTexture);
                holeShader.setSampler("ColorField", minecraft.getTextureManager().getTexture(COLORS));
                holeShader.safeGetUniform("InverseProjection").set(inverseProjection);
                holeShader.safeGetUniform("InverseView").set(inverseView);
                holeShader.safeGetUniform("ViewProjection").set(new Matrix4f(projection).mul(view));
                holeShader.safeGetUniform("OpticalOrigin").set(opticalOrigin);
                holeShader.safeGetUniform("CameraOffset").set((float) relative.x, (float) relative.y, (float) relative.z);
                holeShader.safeGetUniform("Time").set(time);
                holeShader.safeGetUniform("DiskRadius").set(DISK_RADIUS);
                holeShader.safeGetUniform("SchwarzschildRadius").set(RS);
                holeShader.safeGetUniform("ObserverRadius").set(distance / RS);
                holeShader.safeGetUniform("InfluenceRadius").set(INFLUENCE);
                holeShader.safeGetUniform("CloseFade").set((float) smoothstep(0.12, 0.22, distance));
                holeShader.safeGetUniform("OrbitSize").set((float) BlackHoleGeodesics.WIDTH, (float) BlackHoleGeodesics.HEIGHT);
                holeShader.safeGetUniform("ImpactLog").set((float) BlackHoleGeodesics.LOG_MIN, (float) BlackHoleGeodesics.LOG_SPAN);
                holeShader.safeGetUniform("RenderMode").set(0);
                RenderSystem.enableScissor(bounds[0], bounds[1], bounds[2], bounds[3]);
                quad(holeShader);
                glow.bindWrite(true);
                RenderSystem.enableBlend();
                RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                holeShader.safeGetUniform("RenderMode").set(1);
                int x = bounds[0] / 4, y = bounds[1] / 4;
                RenderSystem.enableScissor(x, y, Math.min(glow.width - x, (bounds[2] + 7) / 4), Math.min(glow.height - y, (bounds[3] + 7) / 4));
                quad(holeShader);
                RenderSystem.disableScissor();
            }
            RenderSystem.disableScissor();
            RenderSystem.disableBlend();
            temporary.bindWrite(true);
            blurShader.setSampler("Source", glow.getColorTextureId());
            blurShader.safeGetUniform("Direction").set(1.0F / glow.width, 0.0F);
            quad(blurShader);
            glow.bindWrite(true);
            blurShader.setSampler("Source", temporary.getColorTextureId());
            blurShader.safeGetUniform("Direction").set(0.0F, 1.0F / glow.height);
            quad(blurShader);
            main.bindWrite(true);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR);
            glowShader.setSampler("Source", glow.getColorTextureId());
            quad(glowShader);
        } finally {
            QUEUED.clear();
            RenderSystem.disableScissor();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            main.bindWrite(true);
        }
    }

    private static void drawLenses(RenderLevelStageEvent event, RenderTarget main) {
        Matrix4f projection = event.getProjectionMatrix();
        var transform = new Matrix4f(projection).mul(event.getModelViewMatrix());
        var previous = RenderSystem.getShader();
        try {
            for (var lens : LENSES) {
                var delta = lens.center().subtract(event.getCamera().getPosition());
                var clip = transform.transform(new Vector4f((float) delta.x, (float) delta.y, (float) delta.z, 1));
                if (clip.w < 0.55F) continue;
                float radius = lens.radius() * Math.abs(projection.m11()) * main.height / (2 * clip.w);
                float fade = Mth.clamp((clip.w - 0.55F) / 0.35F, 0, 1)
                        * Mth.clamp((clip.w / lens.radius() - 0.45F) * 2, 0, 1);
                if (fade <= 0) continue;
                if (radius < 3) continue;
                float x = (clip.x / clip.w + 1) * main.width * 0.5F;
                float y = (clip.y / clip.w + 1) * main.height * 0.5F;
                int left = Math.max(0, (int) (x - radius) - 1);
                int bottom = Math.max(0, (int) (y - radius) - 1);
                int right = Math.min(main.width, (int) (x + radius) + 2);
                int top = Math.min(main.height, (int) (y + radius) + 2);
                if (left >= right || bottom >= top) continue;
                ensureScene(main);
                copyScene(main, left, bottom, right, top);
                bindColor(main);
                RenderSystem.enableScissor(left, bottom, right - left, top - bottom);
                RenderSystem.disableDepthTest();
                RenderSystem.depthMask(false);
                RenderSystem.disableBlend();
                lensShader.setSampler("SceneColor", sceneCopy.getColorTextureId());
                lensShader.setSampler("SceneDepth", main.getDepthTextureId());
                lensShader.safeGetUniform("Lens").set(x, y, radius, clip.w);
                lensShader.safeGetUniform("Depth").set(projection.m22(), projection.m32(), lens.radius());
                lensShader.safeGetUniform("Strength").set(lens.strength() * fade);
                quad(lensShader);
                RenderSystem.disableScissor();
            }
        } finally {
            RenderSystem.disableScissor();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.setShader(() -> previous);
            main.bindWrite(true);
        }
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        QUEUED.clear();
        LENSES.clear();
        releaseTargets();
        if (colorFramebuffer != 0) {
            GlStateManager._glDeleteFramebuffers(colorFramebuffer);
            colorFramebuffer = 0;
        }
        if (geodesics != null) {
            RenderSystem.deleteTexture(orbitTexture);
            RenderSystem.deleteTexture(cameraTexture);
            geodesics = null;
        }
    }

    private static void releaseTargets() {
        if (sceneCopy == null) return;
        sceneCopy.destroyBuffers();
        if (glow != null) glow.destroyBuffers();
        if (temporary != null) temporary.destroyBuffers();
        sceneCopy = glow = temporary = null;
    }

    private static void ensureScene(RenderTarget main) {
        if (sceneCopy != null && sceneCopy.width == main.width && sceneCopy.height == main.height) return;
        releaseTargets();
        sceneCopy = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
        sceneCopy.setFilterMode(GL11.GL_LINEAR);
    }

    private static void ensureTargets(RenderTarget main) {
        ensureScene(main);
        if (glow != null) return;
        glow = new TextureTarget(Math.max(1, main.width / 4), Math.max(1, main.height / 4), false, Minecraft.ON_OSX);
        temporary = new TextureTarget(glow.width, glow.height, false, Minecraft.ON_OSX);
        glow.setFilterMode(GL11.GL_LINEAR);
        temporary.setFilterMode(GL11.GL_LINEAR);
    }

    private static void ensureOrbits() {
        if (geodesics != null) return;
        geodesics = new BlackHoleGeodesics();
        orbitTexture = GL11.glGenTextures();
        cameraTexture = GL11.glGenTextures();
        upload(orbitTexture, BlackHoleGeodesics.WIDTH, BlackHoleGeodesics.HEIGHT, geodesics.data(), false);
        upload(cameraTexture, BlackHoleGeodesics.WIDTH, 1, cameraRow, false);
    }

    private static void upload(int texture, int width, int height, float[] pixels, boolean update) {
        FloatBuffer buffer = MemoryUtil.memAllocFloat(pixels.length);
        int previousUnit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int rowLength = GL11.glGetInteger(GL11.GL_UNPACK_ROW_LENGTH);
        int skipRows = GL11.glGetInteger(GL11.GL_UNPACK_SKIP_ROWS);
        int skipPixels = GL11.glGetInteger(GL11.GL_UNPACK_SKIP_PIXELS);
        int alignment = GL11.glGetInteger(GL11.GL_UNPACK_ALIGNMENT);
        try {
            buffer.put(pixels).flip();
            // NativeImage atlas uploads leave row/skip state behind. This is a
            // tightly packed float buffer; inherited offsets can read past it.
            GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH, 0);
            GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS, 0);
            GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS, 0);
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 4);
            RenderSystem.activeTexture(GL13.GL_TEXTURE0);
            RenderSystem.bindTexture(texture);
            if (update) GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, width, height, GL11.GL_RGBA, GL11.GL_FLOAT, buffer);
            else {
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_RGBA32F, width, height, 0, GL11.GL_RGBA, GL11.GL_FLOAT, buffer);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            }
            RenderSystem.bindTexture(0);
        } finally {
            GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH, rowLength);
            GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS, skipRows);
            GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS, skipPixels);
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, alignment);
            RenderSystem.activeTexture(previousUnit);
            MemoryUtil.memFree(buffer);
        }
    }

    private static void copyScene(RenderTarget main) {
        copyScene(main, 0, 0, main.width, main.height);
    }

    private static void copyScene(RenderTarget main, int left, int bottom, int right, int top) {
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, sceneCopy.frameBufferId);
        GlStateManager._glBlitFrameBuffer(left, bottom, right, top, left, bottom, right, top,
                GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
    }

    static void bindColor(RenderTarget main) {
        // Sampling the world's depth is safe only while it is detached from the draw framebuffer.
        if (colorFramebuffer == 0) colorFramebuffer = GlStateManager.glGenFramebuffers();
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, colorFramebuffer);
        GlStateManager._glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0,
                GL11.GL_TEXTURE_2D, main.getColorTextureId(), 0);
        RenderSystem.viewport(0, 0, main.viewWidth, main.viewHeight);
    }

    static int[] bounds(Vec3 relative, float radius, Matrix4f transform, RenderTarget main) {
        int width = main.width, height = main.height;
        if (Math.abs(relative.x) <= radius && Math.abs(relative.y) <= radius && Math.abs(relative.z) <= radius) {
            return new int[]{0, 0, width, height};
        }
        float minX = 1, minY = 1, maxX = -1, maxY = -1;
        boolean near = false, inFront = false;
        for (int x = -1; x <= 1; x += 2) for (int y = -1; y <= 1; y += 2) for (int z = -1; z <= 1; z += 2) {
            Vector4f p = transform.transform(new Vector4f((float) relative.x + x * radius,
                    (float) relative.y + y * radius, (float) relative.z + z * radius, 1));
            if (p.w <= 0.01F) { near = true; continue; }
            inFront = true;
            minX = Math.min(minX, p.x / p.w); maxX = Math.max(maxX, p.x / p.w);
            minY = Math.min(minY, p.y / p.w); maxY = Math.max(maxY, p.y / p.w);
        }
        if (!inFront) return null;
        if (near) return new int[]{0, 0, width, height};
        if (maxX < -1 || minX > 1 || maxY < -1 || minY > 1) return null;
        int x = Math.clamp((int) Math.floor((minX * 0.5 + 0.5) * width) - 2, 0, width);
        int y = Math.clamp((int) Math.floor((minY * 0.5 + 0.5) * height) - 2, 0, height);
        int right = Math.clamp((int) Math.ceil((maxX * 0.5 + 0.5) * width) + 2, 0, width);
        int top = Math.clamp((int) Math.ceil((maxY * 0.5 + 0.5) * height) + 2, 0, height);
        return right > x && top > y ? new int[]{x, y, right - x, top - y} : null;
    }

    private static double smoothstep(double a, double b, double x) {
        double t = Math.clamp((x - a) / (b - a), 0, 1);
        return t * t * (3 - 2 * t);
    }

    static void quad(ShaderInstance shader) {
        RenderSystem.setShader(() -> shader);
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.addVertex(-1, -1, 0).setUv(0, 0);
        buffer.addVertex(1, -1, 0).setUv(1, 0);
        buffer.addVertex(1, 1, 0).setUv(1, 1);
        buffer.addVertex(-1, 1, 0).setUv(0, 1);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }
}
