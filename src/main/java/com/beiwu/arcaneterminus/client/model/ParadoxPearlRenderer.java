package com.beiwu.arcaneterminus.client.model;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.client.render.PearlStarRenderType;
import com.beiwu.arcaneterminus.client.render.PearlSkyTexture;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import committee.nova.mods.avaritia.api.client.render.buffer.AlphaOverrideVertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

import java.util.concurrent.ThreadLocalRandom;

public final class ParadoxPearlRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ModelResourceLocation MODEL =
            ModelResourceLocation.inventory(ArcaneTerminus.identifier("causality_collapser_pearl"));

    public ParadoxPearlRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static void install(ModelEvent.ModifyBakingResult event) {
        event.getModels().computeIfPresent(MODEL, (key, model) -> new PearlModel(model));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay) {
        if (!(Minecraft.getInstance().getModelManager().getModel(MODEL) instanceof PearlModel model)) {
            return;
        }
        boolean textured = context != ItemDisplayContext.GUI && IrisCompat.shadersActive();
        var layer = textured ? PearlSkyTexture.request() : PearlStarRenderType.layer();
        var renderer = Minecraft.getInstance().getItemRenderer();
        for (var pass : model.base().getRenderPasses(stack, true)) {
            for (var type : pass.getRenderTypes(stack, true)) {
                if (context == ItemDisplayContext.GUI) {
                    float scale = 0.95F + ThreadLocalRandom.current().nextFloat() * 0.15F;
                    pose.pushPose();
                    try {
                        pose.translate((1 - scale) / 2, (1 - scale) / 2, 0);
                        pose.scale(scale, scale, 1.0001F);
                        renderer.renderModelLists(pass, stack, light, overlay, pose,
                                new AlphaOverrideVertexConsumer(buffers.getBuffer(type), 0.6));
                    } finally {
                        pose.popPose();
                    }
                }
                renderer.renderModelLists(pass, stack, light, overlay, pose,
                        ItemRenderer.getFoilBufferDirect(buffers, type, true, stack.hasFoil()));
                if (!textured && layer != null && buffers instanceof MultiBufferSource.BufferSource batch) {
                    batch.endBatch(type);
                }
            }
        }
        if (layer == null || IrisCompat.isShadowPass()) return;
        var stars = buffers.getBuffer(layer);
        // The five rectangles reproduce the stepped 16-pixel core mask.
        for (float z : new float[]{7.25F / 16, 8.75F / 16}) {
            coreRect(pose, stars, 6, 4, 10, 12, z, textured);
            coreRect(pose, stars, 5, 5, 6, 11, z, textured);
            coreRect(pose, stars, 10, 5, 11, 11, z, textured);
            coreRect(pose, stars, 4, 6, 5, 10, z, textured);
            coreRect(pose, stars, 11, 6, 12, 10, z, textured);
        }
        if (!textured && buffers instanceof MultiBufferSource.BufferSource batch) {
            batch.endBatch(layer);
        }
    }

    private static void coreRect(PoseStack pose, VertexConsumer buffer,
                                 int x0, int y0, int x1, int y1, float z, boolean textured) {
        float left = x0 / 16F, right = x1 / 16F;
        float bottom = y0 / 16F, top = y1 / 16F;
        vertex(pose, buffer, left, bottom, z, textured);
        vertex(pose, buffer, right, bottom, z, textured);
        vertex(pose, buffer, right, top, z, textured);
        vertex(pose, buffer, left, top, z, textured);
    }

    private static void vertex(PoseStack pose, VertexConsumer buffer, float x, float y, float z, boolean textured) {
        var vertex = buffer.addVertex(pose.last(), x, y, z);
        if (textured) {
            vertex.setColor(-1).setUv(2 * x - 0.5F, 2 * y - 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                    .setNormal(pose.last(), 0, 0, z > 0.5F ? 1 : -1);
        } else {
            vertex.setUv(x + 2, y);
        }
    }

    private static final class PearlModel extends BakedModelWrapper<BakedModel> {
        PearlModel(BakedModel model) {
            super(model);
        }

        BakedModel base() {
            return originalModel;
        }

        @Override
        public boolean isCustomRenderer() {
            return true;
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
            originalModel.applyTransform(context, pose, leftHand);
            return this;
        }
    }
}
