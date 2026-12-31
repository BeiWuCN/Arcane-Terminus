package com.beiwu.arcaneterminus.recipe;

import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.world.item.crafting.Ingredient;

public final class PearlSubstitution {
    private PearlSubstitution() {}

    public static Ingredient expand(Ingredient ingredient) {
        if (ingredient.isCustom()) return ingredient;
        var values = ingredient.getValues();
        if (values.length == 1 && values[0] instanceof Ingredient.ItemValue value
                && value.item().is(TTItems.PRIMORDIAL_PEARL.get())) {
            return Ingredient.of(TTItems.PRIMORDIAL_PEARL.get(), ATItems.EXTREMELY_PRIMORDIAL_PEARL.get());
        }
        return ingredient;
    }
}
