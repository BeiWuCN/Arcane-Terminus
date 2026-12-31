package com.beiwu.arcaneterminus.client.render.blockentity;

import com.beiwu.arcaneterminus.block.HalahalaUrnBlockEntity;
import com.leclowndu93150.thaumaturge.client.render.ItemRenderHelper;
import com.leclowndu93150.thaumaturge.client.render.blockentity.LegacyItemLift;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;

public final class HalahalaUrnRenderer implements BlockEntityRenderer<HalahalaUrnBlockEntity> {
    public HalahalaUrnRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public AABB getRenderBoundingBox(HalahalaUrnBlockEntity urn) {
        return new AABB(urn.getBlockPos()).expandTowards(0, 1, 0);
    }

    @Override
    public void render(HalahalaUrnBlockEntity urn, float partial, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        var stack = urn.catalyst();
        if (stack.isEmpty() || urn.getLevel() == null) return;
        pose.pushPose();
        pose.translate(0.5, 1, 0.5);
        pose.scale(1.25F, 1.25F, 1.25F);
        pose.mulPose(Axis.YP.rotationDegrees(urn.getLevel().getGameTime() % 360 + partial));
        pose.translate(0, LegacyItemLift.bottomLift(stack, ItemDisplayContext.GROUND) + 1F / 16, 0);
        ItemRenderHelper.render(stack, ItemDisplayContext.GROUND, pose, buffers, light, overlay, urn.getBlockPos().hashCode());
        pose.popPose();
    }
}
