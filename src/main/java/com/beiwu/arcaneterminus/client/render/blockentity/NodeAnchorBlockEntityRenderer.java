package com.beiwu.arcaneterminus.client.render.blockentity;

import com.beiwu.arcaneterminus.block.NodeAnchorBlock;
import com.beiwu.arcaneterminus.block.NodeAnchorBlockEntity;
import com.beiwu.arcaneterminus.client.render.NodeBubbleRenderType;
import com.beiwu.arcaneterminus.config.ATClientConfigs;
import com.leclowndu93150.thaumaturge.client.effect.LateWorldRenderQueue;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public final class NodeAnchorBlockEntityRenderer
        implements BlockEntityRenderer<NodeAnchorBlockEntity> {
    private static final float BUBBLE_HALF = 0.85F;
    private static final float BUBBLE_ALPHA_BASE = 0.62F;
    private static final float BUBBLE_ALPHA_PULSE = 0.05F;
    private static final float BUBBLE_PULSE_PERIOD = 16.0F;
    private static final int BUBBLE_LIGHT = 220;

    public NodeAnchorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static void drawBubble(PoseStack poseStack, MultiBufferSource buffers, int color) {
        poseStack.pushPose();
        poseStack.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer buffer = buffers.getBuffer(NodeBubbleRenderType.PRISMATIC);
        buffer.addVertex(pose, -BUBBLE_HALF, -BUBBLE_HALF, 0.0F)
                .setUv(0.0F, 1.0F)
                .setColor(color)
                .setLight(BUBBLE_LIGHT);
        buffer.addVertex(pose, BUBBLE_HALF, -BUBBLE_HALF, 0.0F)
                .setUv(1.0F, 1.0F)
                .setColor(color)
                .setLight(BUBBLE_LIGHT);
        buffer.addVertex(pose, BUBBLE_HALF, BUBBLE_HALF, 0.0F)
                .setUv(1.0F, 0.0F)
                .setColor(color)
                .setLight(BUBBLE_LIGHT);
        buffer.addVertex(pose, -BUBBLE_HALF, BUBBLE_HALF, 0.0F)
                .setUv(0.0F, 0.0F)
                .setColor(color)
                .setLight(BUBBLE_LIGHT);
        poseStack.popPose();
    }

    @Override
    public void render(NodeAnchorBlockEntity anchor, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffers, int light, int overlay) {
        LocalPlayer player = Minecraft.getInstance().player;
        float ticks = player == null ? 0.0F : player.tickCount + partialTicks;
        poseStack.pushPose();
        if (anchor.getBlockState().getValue(NodeAnchorBlock.FACING) == Direction.DOWN) {
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
            poseStack.translate(-0.5F, -0.5F, -0.5F);
        }
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.XN.rotationDegrees(90.0F));
        NodeAnchorMeshes.submitMesh(ticks, anchor.count, poseStack, buffers, light);
        poseStack.popPose();

        Level level = anchor.getLevel();
        if (level == null || !ATClientConfigs.NODE_ANCHOR_BUBBLE.getAsBoolean()) return;
        BlockPos pos = anchor.getBlockPos();
        BlockPos node = pos.above();
        if (!(level.getBlockEntity(node) instanceof BlockEntityNode)) {
            node = pos.below();
            if (!(level.getBlockEntity(node) instanceof BlockEntityNode)) return;
        }
        float pulse = Mth.sin(ticks / BUBBLE_PULSE_PERIOD) * BUBBLE_ALPHA_PULSE + BUBBLE_ALPHA_BASE;
        int color = ARGB32.color((int) (pulse * 255.0F), 0xFFFFFF);
        LateWorldRenderQueue.enqueue(Vec3.atCenterOf(node), (pose, target) -> drawBubble(pose, target, color));
    }

    @Override
    public boolean shouldRenderOffScreen(NodeAnchorBlockEntity anchor) {
        return true;
    }

    @Override
    public @NonNull AABB getRenderBoundingBox(@NonNull NodeAnchorBlockEntity anchor) {
        BlockPos pos = anchor.getBlockPos();
        return new AABB(pos).inflate(BUBBLE_HALF - 0.5, BUBBLE_HALF + 0.5, BUBBLE_HALF - 0.5);
    }
}
