package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.recipe.PearlSubstitution;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneShapelessCraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

@Mixin(ArcaneShapelessCraftingRecipe.class)
abstract class ArcaneShapelessCraftingRecipeMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static List<Ingredient> arcaneTerminus$allowPearl(List<Ingredient> ingredients) {
        return ingredients.stream().map(PearlSubstitution::expand).toList();
    }
}
