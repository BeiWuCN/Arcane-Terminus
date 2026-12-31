package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.recipe.PearlSubstitution;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;
import java.util.Optional;

@Mixin(InfusionRecipe.class)
abstract class InfusionRecipeMixin {
    @ModifyVariable(method = "<init>(Lnet/minecraft/world/item/crafting/Ingredient;Ljava/util/List;Lcom/leclowndu93150/thaumaturge/api/aspect/AspectList;ILjava/util/Optional;Ljava/util/Optional;ZLjava/util/Optional;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static List<Ingredient> arcaneTerminus$allowPearl(List<Ingredient> ingredients,
            @Local(argsOnly = true, ordinal = 0) Optional<ItemStack> result) {
        if (result.isPresent() && result.get().is(ATItems.EXTREMELY_PRIMORDIAL_PEARL)) return ingredients;
        return ingredients.stream().map(PearlSubstitution::expand).toList();
    }
}
