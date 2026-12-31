package com.beiwu.arcaneterminus.client.render.entity;

import com.beiwu.arcaneterminus.client.render.blackhole.OriginBlackHoleRenderer;
import com.beiwu.arcaneterminus.client.render.blackhole.PrismBlackHoleRenderer;
import com.beiwu.arcaneterminus.client.render.blackhole.PrismWorldPass;
import com.beiwu.arcaneterminus.entity.ParadoxBlackHoleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.inventory.InventoryMenu;

public final class ParadoxBlackHoleRenderer extends EntityRenderer<ParadoxBlackHoleEntity> {
    private static final float COLLAPSE_TICKS = 6.0F;
    // The farthest visible pixel across the disk frames is 1.238 times the quad half-width.
    private static final float DISK_SPRITE_EXTENT = 1.24F;
    private final PrismBlackHoleRenderer prism = new PrismBlackHoleRenderer("paradox_star");

    public ParadoxBlackHoleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(ParadoxBlackHoleEntity hole, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        float age = hole.getAge() + partialTick;
        float collapse = ease((ParadoxBlackHoleEntity.LIFETIME - age) / COLLAPSE_TICKS);
        if (collapse <= 0.0F) {
            return;
        }
        float coreFormation = ease(age / 62.0F);
        float coreGrowth = hole.coreGrowth(partialTick);
        float diskGrowth = hole.diskGrowth(partialTick);
        float craterRadius = hole.craterRadius();
        float core = 0.12F + 1.05F * coreFormation + 0.66F * coreGrowth;
        float disk = 0.42F + 3.10F * ease(age / 33.0F) + 2.20F * diskGrowth;
        if (craterRadius > 0.0F) {
            float diskLimit = craterRadius / DISK_SPRITE_EXTENT;
            core = 0.24F * diskLimit * Math.min(1.0F, 0.31F + 0.57F * coreFormation + 0.20F * coreGrowth);
            disk = diskLimit * Math.min(1.0F, 0.34F + 0.52F * ease(age / 95.0F) + 0.20F * diskGrowth);
        }
        float coreHalfSize = core * collapse;
        float shell = coreHalfSize * PrismBlackHoleRenderer.OUTER_SHELL_SCALE;
        Vec3 center = hole.getPosition(partialTick);
        Vec3 eye = entityRenderDispatcher.camera.getPosition().subtract(center);
        boolean outsideShell = Math.abs(eye.x) > shell || Math.abs(eye.y) > shell || Math.abs(eye.z) > shell;
        if (outsideShell) {
            OriginBlackHoleRenderer.enqueueLens(center, Math.max(disk * collapse * 1.28F, shell * 2.55F), 0.135F);
        }
        float thickness = Math.min(disk * 0.013F, 0.05F) * collapse;
        if (PrismWorldPass.enqueue(prism, center, coreHalfSize, disk * collapse, thickness,
                OverlayTexture.NO_OVERLAY, outsideShell)) {
            return;
        }
        prism.render(pose.last(), buffers, coreHalfSize, disk * collapse,
                thickness, OverlayTexture.NO_OVERLAY, outsideShell);
    }

    private static float ease(float progress) {
        float t = Mth.clamp(progress, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    @Override
    public ResourceLocation getTextureLocation(ParadoxBlackHoleEntity hole) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
