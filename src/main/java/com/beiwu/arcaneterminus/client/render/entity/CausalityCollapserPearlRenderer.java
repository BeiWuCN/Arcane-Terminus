package com.beiwu.arcaneterminus.client.render.entity;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.client.render.WorldGlowPass;
import com.beiwu.arcaneterminus.client.render.blackhole.OriginBlackHoleRenderer;
import com.beiwu.arcaneterminus.entity.CausalityCollapserPearlEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.inventory.InventoryMenu;


public final class CausalityCollapserPearlRenderer extends EntityRenderer<CausalityCollapserPearlEntity> {
    private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath("neoforge", "white");
    private static final ResourceLocation TRAIL = WHITE.withPath("textures/white.png");
    public CausalityCollapserPearlRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(CausalityCollapserPearlEntity pearl) {
        return InventoryMenu.BLOCK_ATLAS;
    }

    @Override
    public void render(CausalityCollapserPearlEntity pearl, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        if (pearl.tickCount < 2 && entityRenderDispatcher.distanceToSqr(pearl) < 0.49) return;
        Vec3 head = pearl.getPosition(partialTick);
        var center = head.add(0, pearl.getBbHeight() * 0.5, 0);
        if (pearl.getDeltaMovement().lengthSqr() > 0.0001) OriginBlackHoleRenderer.enqueueLens(center, 0.47F, 0.067F);
        pose.pushPose();
        try {
            pose.translate(0, pearl.getBbHeight() * 0.5, 0);
            if (!WorldGlowPass.enqueueTrail(TRAIL, (vertices, camera) -> {
                Vec3 view = center.subtract(camera.getPosition());
                PoseStack local = new PoseStack();
                local.translate(view.x, view.y, view.z);
                trail(pearl, head, view, local, vertices);
            })) {
                trail(pearl, head, center.subtract(entityRenderDispatcher.camera.getPosition()), pose,
                        buffers.getBuffer(RenderType.entityTranslucentEmissive(TRAIL, false)));
            }
            pose.mulPose(entityRenderDispatcher.cameraOrientation());
            pose.scale(0.65F, 0.65F, 0.65F);
            Minecraft.getInstance().getItemRenderer().renderStatic(
                    com.beiwu.arcaneterminus.registry.ATItems.CAUSALITY_COLLAPSER_PEARL.toStack(),
                    net.minecraft.world.item.ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    pose, buffers, pearl.level(), pearl.getId());
        } finally {
            pose.popPose();
        }
    }

    private static void trail(CausalityCollapserPearlEntity pearl, Vec3 head, Vec3 view, PoseStack pose, VertexConsumer vertices) {
        Vec3 previous = head;
        Vec3 side = pearl.getDeltaMovement().cross(view).normalize();
        float length = 0;
        for (int i = 0; i < pearl.trailLength(); i++) {
            Vec3 end = pearl.trailPoint(i);
            double distance = previous.distanceTo(end);
            if (distance > 3) break;
            if (distance < 0.001) continue;
            float next = Math.min(1, length + (float) distance / 1.9F);
            Vec3 a = previous.subtract(head);
            Vec3 b = previous.lerp(end, (next - length) * 1.9 / distance).subtract(head);
            edge(vertices, pose, a, side, length, 1);
            edge(vertices, pose, a, side, length, -1);
            edge(vertices, pose, b, side, next, -1);
            edge(vertices, pose, b, side, next, 1);
            if (next >= 1) break;
            length = next;
            previous = end;
        }
    }

    private static void edge(VertexConsumer vertices, PoseStack pose, Vec3 center, Vec3 side, float progress, int sign) {
        var p = center.add(side.scale(0.056 * sign * (1 - progress)));
        vertices.addVertex(pose.last(), (float) p.x, (float) p.y, (float) p.z)
                .setColor(0.58F, 0.88F - 0.52F * progress, 1, 0.85F * (1 - progress))
                .setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(), 0, 1, 0);
    }
}
