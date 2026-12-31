package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.client.CollectorPage;
import com.beiwu.arcaneterminus.client.CollapsePage;
import com.beiwu.arcaneterminus.recipe.PulvisDustTriggerMultiblockRecipe;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.leclowndu93150.thaumaturge.client.render.research.RecipeDisplayCache;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(RecipeDisplayCache.class)
public abstract class RecipeDisplayCacheMixin {
    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    private static List<RecipeHolder<?>> arcaneTerminus$showBlueprint(List<RecipeHolder<?>> pages) {
        if (pages.size() == 1 && pages.getFirst().value() instanceof PulvisDustTriggerMultiblockRecipe pulvis) {
            return List.of(new RecipeHolder<>(pages.getFirst().id(), pulvis.delegate()));
        }
        return pages;
    }

    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$collection(ResourceLocation id, CallbackInfoReturnable<List<RecipeHolder<?>>> cir) {
        var collapse = CollapsePage.find(id);
        if (collapse != null) {
            cir.setReturnValue(collapse.bookmark());
            return;
        }
        CollectorPage page = CollectorPage.find(id);
        if (page != null) cir.setReturnValue(page.bookmark());
    }
}
