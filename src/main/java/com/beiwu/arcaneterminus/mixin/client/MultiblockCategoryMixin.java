package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.recipe.PulvisDustTriggerMultiblockRecipe;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.compat.jei.category.MultiblockCategory")
public abstract class MultiblockCategoryMixin {
    @ModifyExpressionValue(method = "setRecipe", at = @At(value = "NEW", target = "net/minecraft/world/item/ItemStack", ordinal = 0))
    private ItemStack arcaneTerminus$showPulvis(ItemStack original, @Local(argsOnly = true) RecipeHolder<?> holder) {
        var level = Minecraft.getInstance().level;
        if (level != null && level.getRecipeManager().byKey(holder.id())
                .filter(recipe -> recipe.value() instanceof PulvisDustTriggerMultiblockRecipe).isPresent()) {
            return ATItems.PULVIS_PHILOSOPHORUM.toStack();
        }
        return original;
    }

    @WrapOperation(method = "drawExtra", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/BlockRenderDispatcher;renderSingleBlock(Lnet/minecraft/world/level/block/state/BlockState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/neoforged/neoforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)V"))
    private void arcaneTerminus$renderPreview(BlockRenderDispatcher dispatcher, BlockState state,
                                             PoseStack pose, MultiBufferSource buffers, int light, int overlay,
                                             ModelData modelData, RenderType renderType,
                                             Operation<Void> original) {
        if (state.is(ATBlocks.LIMIT_MATRIX.get())) {
            // The entity-animated block needs its item model in JEI's synthetic scene.
            var minecraft = Minecraft.getInstance();
            var model = minecraft.getModelManager().getModel(
                    ModelResourceLocation.inventory(ArcaneTerminus.identifier("limit_matrix")));
            minecraft.getItemRenderer().renderModelLists(model, new ItemStack(ATItems.LIMIT_MATRIX.get()),
                    light, overlay, pose, buffers.getBuffer(RenderType.cutout()));
            return;
        }
        original.call(dispatcher, state, pose, buffers, light, overlay, modelData, renderType);
    }
}
