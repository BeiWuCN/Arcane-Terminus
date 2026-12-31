package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.api.recipe.IArcaneCraftingInput;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneCraftingRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArcaneCraftingRecipe.class)
public abstract class ArcaneCraftingRecipeMixin {
    @Inject(method = "getRemainingItems(Lcom/leclowndu93150/thaumaturge/api/recipe/IArcaneCraftingInput;)Lnet/minecraft/core/NonNullList;", at = @At("RETURN"))
    private void arcaneTerminus$keepPearlCatalyst(IArcaneCraftingInput input,
            CallbackInfoReturnable<NonNullList<ItemStack>> result) {
        for (int slot = 0; slot < input.width() * input.height(); slot++) {
            ItemStack pearl = input.items().get(slot);
            if (pearl.is(ATItems.EXTREMELY_PRIMORDIAL_PEARL)) {
                result.getReturnValue().set(slot, pearl.copyWithCount(1));
            }
        }
    }
}
