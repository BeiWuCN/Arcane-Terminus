package com.beiwu.arcaneterminus.client.render.blackhole;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.client.render.BoxGeometry;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

import java.util.ArrayList;
import java.util.List;

public final class PrismBlackHoleRenderer {
    public static final float OUTER_SHELL_SCALE = 12F / 7F;
    private static final ResourceLocation DARK_CORE = ArcaneTerminus.identifier("block/origin_prism_core");
    private static final ResourceLocation PRISM_ORBIT = ArcaneTerminus.identifier("block/origin_prism_orbit");
    public static final float PRISM_DISK_HALF_HEIGHT = 0.012F;
    public static final PrismBlackHoleRenderer ORIGIN_WHITE_HOLE = new PrismBlackHoleRenderer(
            PRISM_ORBIT, ArcaneTerminus.identifier("block/origin_white_hole_core"));
    public static final PrismBlackHoleRenderer COLLAPSED_STAR = new PrismBlackHoleRenderer(PRISM_ORBIT, DARK_CORE);
    private static final int ORBIT_WIDTH = 128;
    private static final int DISK_SIZE = 32;
    private static final int INNER_U = 48;
    private static final int DISK_U = 96;
    private final ResourceLocation orbitId;
    private final ResourceLocation coreId;
    private TextureAtlasSprite edgeSprite;
    private List<DiskEdge> diskEdges = List.of();

    public PrismBlackHoleRenderer(String texturePrefix) {
        this(ArcaneTerminus.identifier("block/" + texturePrefix + "_orbit"), DARK_CORE);
    }

    private PrismBlackHoleRenderer(ResourceLocation orbitId, ResourceLocation coreId) {
        this.orbitId = orbitId;
        this.coreId = coreId;
    }

    public boolean render(PoseStack.Pose transform, MultiBufferSource buffers, float coreHalfSize,
                          float diskHalfSize, float diskHalfHeight, int overlay) {
        return render(transform, buffers, coreHalfSize, diskHalfSize, diskHalfHeight, overlay, true);
    }

    public boolean render(PoseStack.Pose transform, MultiBufferSource buffers, float coreHalfSize,
                          float diskHalfSize, float diskHalfHeight, int overlay, boolean showVolumes) {
        return render(transform, transform, buffers, coreHalfSize, diskHalfSize, diskHalfHeight, overlay, showVolumes);
    }

    public boolean render(PoseStack.Pose transform, PoseStack.Pose diskPose, MultiBufferSource buffers,
                          float coreHalfSize, float diskHalfSize, float diskHalfHeight, int overlay, boolean showVolumes) {
        var atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        TextureAtlasSprite orbit = atlas.apply(orbitId);
        TextureAtlasSprite core = atlas.apply(coreId);
        TextureAtlasSprite dark = atlas.apply(DARK_CORE);
        if (!orbit.contents().name().equals(orbitId) || !core.contents().name().equals(coreId)
                || !dark.contents().name().equals(DARK_CORE)) {
            return false;
        }

        if (showVolumes) {
            VertexConsumer volumes = buffers.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));
            VertexConsumer coreFaces = core.wrap(volumes);
            VertexConsumer prismFaces = orbit.wrap(volumes);
            volume(transform, coreFaces, coreHalfSize, false, 0xFFFFFFFF, 0, 64, 64);
            float rimRadius = coreHalfSize * (7.45F / 7F);
            if (this == ORIGIN_WHITE_HOLE) {
                // The slightly larger inward cube leaves a thin dark line around the white core.
                volume(transform, dark.wrap(volumes), rimRadius, true, 0xFFFFFFFF, 0, 64, 64);
            } else {
                volume(transform, prismFaces, rimRadius, true, 0xFFFFFFFF, INNER_U, ORBIT_WIDTH, DISK_SIZE);
            }
            volume(transform, coreFaces, coreHalfSize * (10F / 7F), true, 0xFFFFFFFF, 0, 64, 64);
            volume(transform, prismFaces, coreHalfSize * (11F / 7F), true, 0xFFFFFFFF, 0, ORBIT_WIDTH, DISK_SIZE);
            volume(transform, prismFaces, coreHalfSize * OUTER_SHELL_SCALE, true, 0xFF969696, 0, ORBIT_WIDTH, DISK_SIZE);
        }

        // The paradox disk only has opaque and transparent texels. Keep it in the
        // cutout pass so shader packs depth-test the visible pixels like solid geometry.
        RenderType diskType = diskHalfSize <= 1F && orbitId.equals(PRISM_ORBIT) && !IrisCompat.shadersActive()
                ? RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS, false)
                : RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);
        VertexConsumer diskBuffer = orbit.wrap(buffers.getBuffer(diskType));
        diskFace(diskBuffer, diskPose, diskHalfSize, diskHalfHeight, overlay);
        diskFace(diskBuffer, diskPose, diskHalfSize, -diskHalfHeight, overlay);
        if (edgeSprite != orbit) {
            diskEdges = buildDiskEdges(orbit);
            edgeSprite = orbit;
        }
        for (DiskEdge edge : diskEdges) {
            float x0 = edge.x0() * diskHalfSize;
            float z0 = edge.z0() * diskHalfSize;
            float x1 = edge.x1() * diskHalfSize;
            float z1 = edge.z1() * diskHalfSize;
            diskVertex(diskBuffer, diskPose, x0, -diskHalfHeight, z0, edge.u(), edge.v(), overlay);
            diskVertex(diskBuffer, diskPose, x1, -diskHalfHeight, z1, edge.u(), edge.v(), overlay);
            diskVertex(diskBuffer, diskPose, x1, diskHalfHeight, z1, edge.u(), edge.v(), overlay);
            diskVertex(diskBuffer, diskPose, x0, diskHalfHeight, z0, edge.u(), edge.v(), overlay);
        }
        return true;
    }

    private static void volume(PoseStack.Pose pose, VertexConsumer buffer, float radius,
                               boolean inward, int color, int textureU, int textureWidth, int textureHeight) {
        float from = inward ? radius : -radius;
        BoxGeometry.box(pose, buffer, from, from, from, -from, -from, -from,
                textureU, 0, 12, 12, 12, textureWidth, textureHeight, color, LightTexture.FULL_BRIGHT, true);
    }

    private static void diskFace(VertexConsumer buffer, PoseStack.Pose pose, float halfSize, float height, int overlay) {
        diskVertex(buffer, pose, -halfSize, height, -halfSize, 0, 0, overlay);
        diskVertex(buffer, pose, -halfSize, height, halfSize, 0, 1, overlay);
        diskVertex(buffer, pose, halfSize, height, halfSize, 1, 1, overlay);
        diskVertex(buffer, pose, halfSize, height, -halfSize, 1, 0, overlay);
    }

    private static List<DiskEdge> buildDiskEdges(TextureAtlasSprite sprite) {
        var pixels = sprite.contents();
        int width = DISK_SIZE, height = DISK_SIZE;
        int[] frames = pixels.getUniqueFrames().toArray();
        List<DiskEdge> edges = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float x0 = (2F * x / width - 1F);
                float x1 = (2F * (x + 1) / width - 1F);
                float z0 = (2F * y / height - 1F);
                float z1 = (2F * (y + 1) / height - 1F);
                float u = (x + 0.5F) / width, v = (y + 0.5F) / height;
                boolean west = false, east = false, north = false, south = false;
                for (int frame : frames) {
                    int pixelX = DISK_U + x;
                    if (pixels.isTransparent(frame, pixelX, y)) continue;
                    west |= x == 0 || pixels.isTransparent(frame, pixelX - 1, y);
                    east |= x == width - 1 || pixels.isTransparent(frame, pixelX + 1, y);
                    north |= y == 0 || pixels.isTransparent(frame, pixelX, y - 1);
                    south |= y == height - 1 || pixels.isTransparent(frame, pixelX, y + 1);
                }
                // Cache the possible side faces; the active atlas frame cuts
                // away sides whose source pixel is transparent on that tick.
                if (west) edges.add(new DiskEdge(x0, z0, x0, z1, u, v));
                if (east) edges.add(new DiskEdge(x1, z0, x1, z1, u, v));
                if (north) edges.add(new DiskEdge(x0, z0, x1, z0, u, v));
                if (south) edges.add(new DiskEdge(x0, z1, x1, z1, u, v));
            }
        }
        return edges;
    }

    private record DiskEdge(float x0, float z0, float x1, float z1, float u, float v) {}

    private static void diskVertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z,
                                   float u, float v, int overlay) {
        float orbitU = (DISK_U + u * DISK_SIZE) / ORBIT_WIDTH;
        buffer.addVertex(pose, x, y, z).setColor(0xFFFFFFFF).setUv(orbitU, v)
                .setOverlay(overlay).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

}
