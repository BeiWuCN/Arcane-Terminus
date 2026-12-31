package com.beiwu.arcaneterminus.client.render.blockentity;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.DevourerChestBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import committee.nova.mods.avaritia.client.render.tile.InfinityChestBlockRender;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.inventory.InventoryMenu;

public final class DevourerChestRenderer implements BlockEntityRenderer<DevourerChestBlockEntity> {
    private static final Material MATERIAL = new Material(InventoryMenu.BLOCK_ATLAS,
            ArcaneTerminus.identifier("block/devourer_chest"));
    private final ModelPart root = InfinityChestBlockRender.createLayer().bakeRoot();

    @Override
    public void render(DevourerChestBlockEntity chest, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        float closed = 1 - chest.getOpenNess(partialTick);
        var facing = chest.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        draw(facing, (closed * closed * closed - 1) * Mth.HALF_PI, pose, buffers, light, overlay);
    }

    public void draw(Direction facing, float angle, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        try {
            pose.translate(0.5, 0.5, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            pose.translate(-0.5, -0.5, -0.5);
            root.getChild("lid").xRot = angle;
            root.getChild("lock").xRot = angle;
            var vertices = MATERIAL.buffer(buffers, RenderType::entityCutout);
            root.render(pose, vertices, light, overlay);
            if (angle < -0.01F) {
                root.getChild("lid").translateAndRotate(pose);
                var teeth = MATERIAL.buffer(buffers, RenderType::entityCutoutNoCull);
                float depth = Math.min(1, -angle * 3) * 2 / 16;
                toothVertex(pose.last(), teeth, 2, 0, 0, 48, light, overlay);
                toothVertex(pose.last(), teeth, 2, -depth, 0, 52, light, overlay);
                toothVertex(pose.last(), teeth, 14, -depth, 24, 52, light, overlay);
                toothVertex(pose.last(), teeth, 14, 0, 24, 48, light, overlay);
            }
        } finally {
            pose.popPose();
        }
    }
    private static void toothVertex(PoseStack.Pose pose, VertexConsumer vertices, int x, float y,
                                    int u, int v, int light, int overlay) {
        vertices.addVertex(pose, x / 16F, y, 13.15F / 16F).setColor(-1).setUv(u / 64F, v / 64F)
                .setOverlay(overlay).setLight(light).setNormal(pose, 0, 0, 1);
    }
}
