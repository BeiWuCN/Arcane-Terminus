package com.beiwu.arcaneterminus.client.model;

import com.beiwu.arcaneterminus.client.render.blockentity.DevourerChestRenderer;
import com.beiwu.arcaneterminus.client.render.blockentity.NineRealmsFurnaceRenderer;
import com.beiwu.arcaneterminus.client.render.blockentity.OriginJarBlockEntityRenderer;
import com.beiwu.arcaneterminus.client.render.blockentity.IridescentWhiteHoleBlockRenderer;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

public final class AnimatedBlockItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ModelResourceLocation FURNACE = ModelResourceLocation.inventory(ATItems.NINE_REALMS_FURNACE.getId());
    private static final ModelResourceLocation JAR = ModelResourceLocation.inventory(ATItems.ORIGIN_JAR.getId());
    private static final ModelResourceLocation MATRIX = ModelResourceLocation.inventory(ATItems.LIMIT_MATRIX.getId());
    private static final ModelResourceLocation WHITE_HOLE = ModelResourceLocation.inventory(ATItems.IRIDESCENT_WHITE_HOLE.getId());
    private final DevourerChestRenderer chest = new DevourerChestRenderer();
    private BlockEntityInfusionMatrix previewMatrix;

    public AnimatedBlockItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static void install(ModelEvent.ModifyBakingResult event) {
        for (var id : new ModelResourceLocation[]{JAR, WHITE_HOLE, FURNACE, ModelResourceLocation.inventory(ATItems.DEVOURER_CHEST.getId())}) {
            event.getModels().computeIfPresent(id, (key, model) -> new InventoryModel(model, !id.equals(JAR)));
        }
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay) {
        var minecraft = Minecraft.getInstance();
        if (stack.is(ATItems.DEVOURER_CHEST.get())) {
            chest.draw(Direction.NORTH, 0, pose, buffers, light, overlay);
            return;
        }
        if (stack.is(ATItems.IRIDESCENT_WHITE_HOLE.get())) {
            IridescentWhiteHoleBlockRenderer.renderPrism(pose, buffers, overlay, 0.65F);
            return;
        }
        if (stack.is(ATItems.NINE_REALMS_FURNACE.get())) {
            if (minecraft.getModelManager().getModel(FURNACE) instanceof InventoryModel model) {
                renderBase(minecraft, model.base(), stack, pose, buffers, light, overlay);
                float partial = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
                long tick = minecraft.level == null ? 0 : minecraft.level.getGameTime();
                NineRealmsFurnaceRenderer.renderStar(tick, partial, 0, pose, buffers);
            }
            return;
        }
        boolean jar = stack.is(ATItems.ORIGIN_JAR.get());
        if (!(minecraft.getModelManager().getModel(jar ? JAR : MATRIX) instanceof InventoryModel model)) return;

        if (jar) {
            renderBase(minecraft, model.base(), stack, pose, buffers, light, overlay);
            OriginJarBlockEntityRenderer.renderPrism(pose, buffers, overlay);
            return;
        }

        if (previewMatrix == null) {
            previewMatrix = new BlockEntityInfusionMatrix(BlockPos.ZERO, ATBlocks.LIMIT_MATRIX.get().defaultBlockState());
            previewMatrix.clientStartUp = 1.0F;
        }
        var renderer = minecraft.getBlockEntityRenderDispatcher().getRenderer(previewMatrix);
        if (renderer == null) {
            renderBase(minecraft, model.base(), stack, pose, buffers, light, overlay);
            return;
        }

        // Leave room for the outer cubes at the widest point of their rotation.
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.scale(0.84F, 0.84F, 0.84F);
        pose.translate(-0.5, -0.5, -0.5);
        float partial = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        renderer.render(previewMatrix, partial, pose, buffers, light, overlay);
        pose.popPose();
    }

    private static void renderBase(Minecraft minecraft, BakedModel model, ItemStack stack, PoseStack pose,
                                   MultiBufferSource buffers, int light, int overlay) {
        var renderer = minecraft.getItemRenderer();
        for (var pass : model.getRenderPasses(stack, true)) {
            for (var type : pass.getRenderTypes(stack, true)) {
                renderer.renderModelLists(pass, stack, light, overlay, pose,
                        ItemRenderer.getFoilBufferDirect(buffers, type, true, stack.hasFoil()));
            }
        }
    }

    private static final class InventoryModel extends BakedModelWrapper<BakedModel> {
        private final boolean allContexts;

        InventoryModel(BakedModel model, boolean allContexts) {
            super(model);
            this.allContexts = allContexts;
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
            BakedModel transformed = originalModel.applyTransform(context, pose, leftHand);
            return allContexts || context == ItemDisplayContext.GUI ? this : transformed;
        }
    }
}
