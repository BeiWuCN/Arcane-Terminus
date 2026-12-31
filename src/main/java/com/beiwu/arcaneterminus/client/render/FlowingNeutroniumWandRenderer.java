package com.beiwu.arcaneterminus.client.render;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.registry.ATWandParts;
import com.leclowndu93150.thaumaturge.api.wands.render.WandRenderContext;
import com.leclowndu93150.thaumaturge.api.wands.render.WandRenderers;
import com.leclowndu93150.thaumaturge.client.model.WandItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.render.TTFlatRenderTypes;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;

/** Animates Arcane Terminus caps and the inlays on their neutronium wands. */
public final class FlowingNeutroniumWandRenderer {
    private static final ResourceLocation ROD_TEXTURE =
            ArcaneTerminus.identifier("textures/models/neutronium_wand_rod.png");
    private static final ResourceLocation FLOW_SPRITE =
            ArcaneTerminus.identifier("block/neutronium_wand_flow");
    private static final ResourceLocation MATRIX_FLOW_SPRITE =
            ArcaneTerminus.identifier("block/neutronium_wand_matrix_flow");
    private static final ResourceLocation INFINITY_CAP_SPRITE =
            ArcaneTerminus.identifier("block/infinity_wand_cap_flow");
    private static final ResourceLocation MATRIX_CAP_SPRITE =
            ArcaneTerminus.identifier("block/crystal_matrix_wand_cap_flow");

    private FlowingNeutroniumWandRenderer() {
    }

    public static void register() {
        WandRenderers.register(100, context -> context.cap() == ATWandParts.INFINITY.get()
                        || context.cap() == ATWandParts.CRYSTAL_MATRIX.get(),
                FlowingNeutroniumWandRenderer::render);
    }

    private static void render(WandRenderContext context) {
        // Resolve on each submission so F3+T never leaves a stale sprite reference.
        var atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        boolean infinity = context.cap() == ATWandParts.INFINITY.get();
        TextureAtlasSprite rodSprite = context.rod() == ATWandParts.NEUTRONIUM.get()
                ? atlas.apply(infinity ? FLOW_SPRITE : MATRIX_FLOW_SPRITE) : null;
        RenderType handRod = RenderType.entityCutoutNoCull(ROD_TEXTURE);
        RenderType flatRod = TTFlatRenderTypes.entityCutoutFlat(ROD_TEXTURE);
        ResourceLocation capSpriteId = infinity ? INFINITY_CAP_SPRITE : MATRIX_CAP_SPRITE;
        TextureAtlasSprite capSprite = atlas.apply(capSpriteId);
        RenderType handCap = RenderType.entityCutoutNoCull(context.cap().texture());
        RenderType flatCap = TTFlatRenderTypes.entityCutoutFlat(context.cap().texture());
        boolean animatedCap = capSpriteId.equals(capSprite.contents().name());
        MultiBufferSource buffers = type -> {
            if (rodSprite != null && (type == handRod || type == flatRod)) {
                var layer = type == handRod ? RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS)
                        : TTFlatRenderTypes.entityCutoutFlat(InventoryMenu.BLOCK_ATLAS);
                return new SteadyRodLight(rodSprite.wrap(context.buffers().getBuffer(layer)));
            }
            if (animatedCap && type == handCap) {
                return capSprite.wrap(context.buffers().getBuffer(
                        RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS)));
            }
            if (animatedCap && type == flatCap) {
                return capSprite.wrap(context.buffers().getBuffer(
                        TTFlatRenderTypes.entityCutoutFlat(InventoryMenu.BLOCK_ATLAS)));
            }
            return context.buffers().getBuffer(type);
        };
        var parts = new WandItemSpecialRenderer.WandArg(context.cap(), context.rod(), context.sceptre(),
                context.hasFocus(), context.focusColor());
        WandItemSpecialRenderer.submitParts(parts, context.poseStack(), buffers, context.light(),
                context.firstPersonHand(), -1, -1);
    }

    private static final class SteadyRodLight extends VertexConsumerWrapper {
        private static final int LIGHT = LightTexture.pack(14, 14);

        SteadyRodLight(VertexConsumer parent) {
            super(parent);
        }

        @Override
        public VertexConsumer setUv2(int block, int sky) {
            parent.setLight(LIGHT);
            return this;
        }
    }
}
