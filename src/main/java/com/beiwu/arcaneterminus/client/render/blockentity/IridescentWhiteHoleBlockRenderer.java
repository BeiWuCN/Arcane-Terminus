package com.beiwu.arcaneterminus.client.render.blockentity;

import com.beiwu.arcaneterminus.client.IngotPalette;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.OptionalDouble;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import com.beiwu.arcaneterminus.block.IridescentWhiteHoleBlockEntity;
import com.beiwu.arcaneterminus.client.render.blackhole.PrismBlackHoleRenderer;
import com.beiwu.arcaneterminus.client.render.blackhole.PrismWorldPass;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.beiwu.arcaneterminus.client.render.blackhole.StellarVolumeRenderer;
import com.beiwu.arcaneterminus.config.ATClientConfigs;
import com.beiwu.arcaneterminus.network.WhiteHoleSightPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public final class IridescentWhiteHoleBlockRenderer implements BlockEntityRenderer<IridescentWhiteHoleBlockEntity> {
    private static final RenderType SOURCE_FRAME = RenderType.create(
            "arcane_terminus_white_hole_frame", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 1536,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.RENDERTYPE_LINES_SHADER)
                    .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(3.0)))
                    .setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setOutputState(RenderStateShard.ITEM_ENTITY_TARGET)
                    .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                    .setCullState(RenderStateShard.NO_CULL)
                    .createCompositeState(false));
    private static final float CORE_HALF_SIZE = 7F / 32F;
    private int lastSightTick = -20;

    public IridescentWhiteHoleBlockRenderer(BlockEntityRendererProvider.Context context) {}

    private static boolean isEnlarged(IridescentWhiteHoleBlockEntity hole) {
        var level = hole.getLevel();
        return level != null && WhiteHoleSightPayload.isRaised(level, hole.getBlockPos());
    }

    @Override
    public void render(IridescentWhiteHoleBlockEntity hole, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        boolean enlarged = isEnlarged(hole);
        float scale = enlarged ? hole.settings().scale() : WhiteHoleSightPayload.BASE_SCALE;
        double lift = enlarged ? WhiteHoleSightPayload.lift(scale, hole.settings().clearance()) : 0;
        Vec3 center = hole.getBlockPos().getCenter().add(0, lift, 0);
        if (IrisCompat.isShadowPass()) return;
        if (enlarged) drawSourceFrame(pose, buffers, (hole.getLevel().getGameTime() % 96 + partialTick) / 96.0);
        var player = Minecraft.getInstance().player;
        if (player != null && player.isScoping() && player.level() == hole.getLevel()
                && (player.tickCount < lastSightTick || player.tickCount - lastSightTick >= 20)
                && WhiteHoleSightPayload.lookingAt(player, center, scale)) {
            lastSightTick = player.tickCount;
            PacketDistributor.sendToServer(new WhiteHoleSightPayload(player.level().dimension().location(),
                    hole.getBlockPos(), scale, enlarged ? hole.settings().clearance() : 0));
        }
        renderPrism(pose, buffers, overlay, scale, lift);
        if (hole.getLevel() != null) {
            boolean halo = ATClientConfigs.WHITE_HOLE_HALO.getAsBoolean();
            boolean lighting = ATClientConfigs.WHITE_HOLE_LIGHT.getAsBoolean();
            if (halo || (enlarged && lighting)) {
                StellarVolumeRenderer.whiteHole(center, scale, halo, enlarged && lighting);
            }
            if (!enlarged && lighting) {
                WhiteHoleSurfaceLight.enqueue(center);
            }
        }
    }

    private static void drawSourceFrame(PoseStack pose, MultiBufferSource buffers, double phase) {
        var lines = buffers.getBuffer(SOURCE_FRAME);
        var transform = pose.last();
        for (int axis = 1; axis <= 4; axis <<= 1) {
            int dx = axis & 1;
            int dy = (axis >> 1) & 1;
            int dz = axis >> 2;
            for (int corner = 0; corner < 8; corner++) {
                if ((corner & axis) != 0) continue;
                for (int end = 0; end < 2; end++) {
                    int vertex = corner | end * axis;
                    int x = vertex & 1;
                    int y = (vertex >> 1) & 1;
                    int z = vertex >> 2;
                    int color = IngotPalette.color(phase + x * 0.25 + y * 0.375 + z * 0.125);
                    lines.addVertex(transform, x * 3 - 1, y * 3 - 1, z * 3 - 1).setColor(0xFF000000 | color).setNormal(transform, dx, dy, dz);
                }
            }
        }
    }

    public static void renderPrism(PoseStack pose, MultiBufferSource buffers, int overlay, float scale) {
        renderPrism(pose, buffers, overlay, scale, 0);
    }

    private static void renderPrism(PoseStack pose, MultiBufferSource buffers, int overlay, float scale, double lift) {
        pose.pushPose();
        pose.translate(0.5, 0.5 + lift, 0.5);
        PrismBlackHoleRenderer.ORIGIN_WHITE_HOLE.render(pose.last(), buffers, CORE_HALF_SIZE * scale,
                scale, PrismBlackHoleRenderer.PRISM_DISK_HALF_HEIGHT * Math.min(1, scale), overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(IridescentWhiteHoleBlockEntity hole) {
        return true;
    }

    @Override
    public boolean shouldRender(IridescentWhiteHoleBlockEntity hole, Vec3 camera) {
        return new ChunkPos(hole.getBlockPos()).getChessboardDistance(
                SectionPos.blockToSectionCoord(camera.x), SectionPos.blockToSectionCoord(camera.z))
                <= ATClientConfigs.WHITE_HOLE_VIEW_CHUNKS.getAsInt();
    }

    @Override
    public AABB getRenderBoundingBox(IridescentWhiteHoleBlockEntity hole) {
        boolean enlarged = isEnlarged(hole);
        float scale = enlarged ? hole.settings().scale() : WhiteHoleSightPayload.BASE_SCALE;
        boolean radiance = ATClientConfigs.WHITE_HOLE_HALO.getAsBoolean() || ATClientConfigs.WHITE_HOLE_LIGHT.getAsBoolean();
        double diameter = 2 * scale * (radiance ? StellarVolumeRenderer.WHITE_HOLE_RADIUS : 1);
        Vec3 center = hole.getBlockPos().getCenter().add(0, enlarged ? WhiteHoleSightPayload.lift(scale, hole.settings().clearance()) : 0, 0);
        return AABB.ofSize(center, diameter, diameter, diameter).minmax(new AABB(hole.getBlockPos()));
    }
}
