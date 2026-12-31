package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.recipe.PearlSubstitution;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneShapedRecipePattern;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;
import java.util.Optional;

@Mixin(ArcaneShapedRecipePattern.class)
abstract class ArcaneShapedRecipePatternMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static List<Optional<Ingredient>> arcaneTerminus$allowPearl(List<Optional<Ingredient>> ingredients) {
        return ingredients.stream().map(entry -> entry.map(PearlSubstitution::expand)).toList();
    }
}
