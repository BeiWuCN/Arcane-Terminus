package com.beiwu.arcaneterminus.client.render.blockentity;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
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
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import static com.beiwu.arcaneterminus.client.render.blackhole.StellarVolumeRenderer.WHITE_HOLE_RADIUS;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class WhiteHoleSurfaceLight {
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final double FACE_OFFSET = 1.0 / 128.0;
    private static final Set<Vec3> SOURCES = new HashSet<>();
    private static ShaderInstance shader;

    private WhiteHoleSurfaceLight() {}

    static void enqueue(Vec3 source) {
        if (shader != null && !IrisCompat.isShadowPass()) {
            SOURCES.add(source);
        }
    }

    @EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
    public static final class Shaders {
        @SubscribeEvent
        public static void register(RegisterShadersEvent event) throws IOException {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ArcaneTerminus.identifier("white_hole_light"), DefaultVertexFormat.POSITION_TEX),
                    loaded -> shader = loaded);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void afterLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || SOURCES.isEmpty()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        var previous = RenderSystem.getShader();
        try {
            if (minecraft.level == null || shader == null) {
                return;
            }

            // Blend against the finished world after the shader pack's material passes.
            minecraft.getMainRenderTarget().bindWrite(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.polygonOffset(-1.0F, -4.0F);
            RenderSystem.enablePolygonOffset();
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE,
                    GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
            RenderSystem.setShader(() -> shader);

            Vec3 camera = event.getCamera().getPosition();
            Matrix4f viewProjection = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix());
            float ticks = minecraft.level.getGameTime() % 120 + event.getPartialTick().getGameTimeDeltaPartialTick(false);
            shader.safeGetUniform("Phase").set(ticks * (float) (Math.TAU / 120.0));
            shader.safeGetUniform("Radius").set(WHITE_HOLE_RADIUS);
            for (Vec3 origin : SOURCES) {
                Vec3 offset = origin.subtract(camera);
                shader.safeGetUniform("LightTransform").set(new Matrix4f(viewProjection)
                        .translate((float) offset.x, (float) offset.y, (float) offset.z));
                BufferBuilder vertices = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                addSurfaces(minecraft.level, BlockPos.containing(origin), origin, camera, vertices);
                var mesh = vertices.build();
                if (mesh != null) {
                    BufferUploader.drawWithShader(mesh);
                }
            }
        } finally {
            SOURCES.clear();
            RenderSystem.disablePolygonOffset();
            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(() -> previous);
        }
    }

    private static void addSurfaces(Level level, BlockPos source, Vec3 origin, Vec3 camera, BufferBuilder vertices) {
        int reach = (int) (WHITE_HOLE_RADIUS + 0.5);
        for (BlockPos pos : BlockPos.betweenClosed(source.offset(-reach, -reach, -reach),
                source.offset(reach, reach, reach))) {
            if (pos.distToCenterSqr(origin) > (WHITE_HOLE_RADIUS + 0.87) * (WHITE_HOLE_RADIUS + 0.87)
                    || !level.isLoaded(pos) || !level.getBlockState(pos).isSolidRender(level, pos)) {
                continue;
            }
            Vec3 center = Vec3.atCenterOf(pos);
            for (Direction direction : DIRECTIONS) {
                var axis = direction.getAxis();
                double sign = direction.getAxisDirection().getStep();
                if ((camera.get(axis) - center.get(axis)) * sign <= 0.5
                        || (origin.get(axis) - center.get(axis)) * sign <= 0.5) continue;
                Vec3 normal = Vec3.atLowerCornerOf(direction.getNormal());
                Vec3 face = center.add(normal.scale(0.5 + FACE_OFFSET));
                Vec3 toLight = origin.subtract(face);
                double planeDistance = toLight.dot(normal);
                if (planeDistance <= 0 || toLight.lengthSqr() >= (WHITE_HOLE_RADIUS + 0.75) * (WHITE_HOLE_RADIUS + 0.75)) {
                    continue;
                }
                var hit = level.clip(new ClipContext(face, origin, ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE, CollisionContext.empty()));
                if (hit.getType() != HitResult.Type.MISS && !hit.getBlockPos().equals(source)) {
                    continue;
                }
                Vec3 across = direction.getAxis() == Direction.Axis.X ? new Vec3(0, 0, 0.5) : new Vec3(0.5, 0, 0);
                Vec3 up = direction.getAxis() == Direction.Axis.Y ? new Vec3(0, 0, 0.5) : new Vec3(0, 0.5, 0);
                Vec3 relative = face.subtract(origin);
                vertex(vertices, relative.subtract(across).subtract(up), planeDistance);
                vertex(vertices, relative.add(across).subtract(up), planeDistance);
                vertex(vertices, relative.add(across).add(up), planeDistance);
                vertex(vertices, relative.subtract(across).add(up), planeDistance);
            }
        }
    }

    private static void vertex(BufferBuilder buffer, Vec3 point, double planeDistance) {
        buffer.addVertex((float) point.x, (float) point.y, (float) point.z).setUv((float) planeDistance, 0);
    }
}
