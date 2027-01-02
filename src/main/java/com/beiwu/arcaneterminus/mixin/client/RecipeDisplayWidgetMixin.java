package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.client.CollectorPage;
import com.beiwu.arcaneterminus.client.CollapsePage;
import com.beiwu.arcaneterminus.client.LimitInfusionBookPage;
import com.beiwu.arcaneterminus.client.TerminusRecipePage;
import com.beiwu.arcaneterminus.recipe.LimitMatrixInfusionRecipe;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.api.recipe.IInfusionRecipe;
import com.leclowndu93150.thaumaturge.client.render.research.RecipeDisplayWidget;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeDisplayWidget.class)
public abstract class RecipeDisplayWidgetMixin {
    @ModifyExpressionValue(method = "drawInfusionPage", at = @At(value = "CONSTANT",
            args = "stringValue=gui.thaumaturge.recipe_type.infusion"))
    private static String arcaneTerminus$infusionLabel(String original, @Local(argsOnly = true) IInfusionRecipe recipe) {
        return recipe instanceof LimitMatrixInfusionRecipe ? "gui.arcane_terminus.limit_matrix_infusion" : original;
    }

    @Inject(method = "drawInfusionPage", at = @At("HEAD"))
    private static void arcaneTerminus$limitInfusionBackground(GuiGraphics graphics, int cx, int cy,
            IInfusionRecipe recipe, CallbackInfo ci) {
        if (recipe instanceof LimitMatrixInfusionRecipe) LimitInfusionBookPage.renderBackground(graphics, cx, cy);
    }

    @WrapOperation(method = "drawInfusionPage", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/client/render/research/RecipeDisplayWidget;blitOverlay(Lnet/minecraft/client/gui/GuiGraphics;IIIIII)V",
            ordinal = 0))
    private static void arcaneTerminus$hideLimitOverlay0(GuiGraphics graphics, int x, int y, int u, int v, int w, int h,
            Operation<Void> original, @Local(argsOnly = true) IInfusionRecipe recipe) {
        if (!(recipe instanceof LimitMatrixInfusionRecipe)) original.call(graphics, x, y, u, v, w, h);
    }

    @WrapOperation(method = "drawInfusionPage", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/client/render/research/RecipeDisplayWidget;blitOverlay(Lnet/minecraft/client/gui/GuiGraphics;IIIIII)V",
            ordinal = 1))
    private static void arcaneTerminus$hideLimitOverlay1(GuiGraphics graphics, int x, int y, int u, int v, int w, int h,
            Operation<Void> original, @Local(argsOnly = true) IInfusionRecipe recipe) {
        if (!(recipe instanceof LimitMatrixInfusionRecipe)) original.call(graphics, x, y, u, v, w, h);
    }

    @WrapOperation(method = "renderBlockPreview(Lnet/minecraft/client/gui/GuiGraphics;FFLjava/util/Map;FFFF[I)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/block/BlockRenderDispatcher;renderSingleBlock(Lnet/minecraft/world/level/block/state/BlockState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/neoforged/neoforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)V"))
    private static void arcaneTerminus$renderLimitMatrix(BlockRenderDispatcher dispatcher, BlockState state,
            PoseStack pose, MultiBufferSource buffers, int light, int overlay, ModelData modelData,
            RenderType renderType, Operation<Void> original) {
        if (!state.is(ATBlocks.LIMIT_MATRIX.get())) {
            original.call(dispatcher, state, pose, buffers, light, overlay, modelData, renderType);
            return;
        }
        dispatcher.getModelRenderer().renderModel(pose.last(), buffers.getBuffer(RenderType.cutout()),
                state, dispatcher.getBlockModel(state), 1.0F, 1.0F, 1.0F, light, overlay, modelData, renderType);
    }

    @Shadow
    private static void drawSlotFrame(GuiGraphics graphics, int cx, int cy) {
        throw new AssertionError();
    }

    @Inject(method = "renderCrafting(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/item/crafting/RecipeHolder;JFI)V",
            at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$renderRecipe(GuiGraphics graphics, int x, int y, RecipeHolder<?> holder,
            long time, float rotation, int layer, CallbackInfo ci) {
        int cx = x + RecipeDisplayWidget.CENTER_OFFSET;
        int cy = y + RecipeDisplayWidget.CENTER_OFFSET;
        var collapse = CollapsePage.find(holder.id());
        if (collapse != null) {
            drawSlotFrame(graphics, cx, cy);
            collapse.renderBook(graphics, cx, cy);
            ci.cancel();
            return;
        }
        CollectorPage collector = CollectorPage.find(holder.id());
        if (collector != null) {
            drawSlotFrame(graphics, cx, cy);
            collector.renderBook(graphics, cx, cy);
            ci.cancel();
            return;
        }
        var page = TerminusRecipePage.forRecipe(holder);
        if (page == null) return;
        drawSlotFrame(graphics, cx, cy);
        page.render(graphics, holder.value(), cx, cy);
        ci.cancel();
    }

    @Inject(method = "hoverItemForDisplay", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$hoverRecipe(int x, int y, RecipeHolder<?> holder, double mouseX, double mouseY,
            CallbackInfoReturnable<RecipeDisplayWidget.ItemHit> cir) {
        var collapse = CollapsePage.find(holder.id());
        if (collapse != null) {
            cir.setReturnValue(collapse.hover(x + RecipeDisplayWidget.CENTER_OFFSET,
                    y + RecipeDisplayWidget.CENTER_OFFSET, mouseX, mouseY));
            return;
        }
        CollectorPage collector = CollectorPage.find(holder.id());
        if (collector != null) {
            cir.setReturnValue(collector.hover(x + RecipeDisplayWidget.CENTER_OFFSET,
                    y + RecipeDisplayWidget.CENTER_OFFSET, mouseX, mouseY));
            return;
        }
        var page = TerminusRecipePage.forRecipe(holder);
        if (page == null) return;
        cir.setReturnValue(page.hover(holder.value(), x + RecipeDisplayWidget.CENTER_OFFSET,
                y + RecipeDisplayWidget.CENTER_OFFSET, mouseX, mouseY));
    }
}
