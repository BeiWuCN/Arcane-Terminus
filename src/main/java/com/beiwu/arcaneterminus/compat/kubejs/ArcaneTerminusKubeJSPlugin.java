package com.beiwu.arcaneterminus.compat.kubejs;

import com.beiwu.arcaneterminus.recipe.NineRealmsRecipe;
import com.beiwu.arcaneterminus.registry.ATRecipeSerializers;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.plugin.builtin.event.ServerEvents;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.script.ScriptManager;
import dev.latvian.mods.kubejs.script.ScriptType;
import net.neoforged.fml.ModList;

public final class ArcaneTerminusKubeJSPlugin implements KubeJSPlugin {
    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        registry.register(ATRecipeSerializers.STELLAR.getId(), furnace());
        registry.register(ATRecipeSerializers.BLACK_HOLE.getId(), furnace());
    }

    private static RecipeSchema furnace() {
        return new RecipeSchema(ItemStackComponent.ITEM_STACK.outputKey("result"),
                IngredientComponent.INGREDIENT.inputKey("ingredient"),
                NumberComponent.intRange(1, NineRealmsRecipe.MAX_INPUT).otherKey("count").optional(1));
    }

    @Override
    public void beforeScriptsLoaded(ScriptManager manager) {
        if (manager.scriptType != ScriptType.SERVER || !(ModList.get().isLoaded("kubethaum")
                || ModList.get().isLoaded("kubejs_thaumaturge"))) return;
        ServerEvents.RECIPE_SCHEMA_REGISTRY.listenJava(ScriptType.SERVER, null, event -> {
            var registry = (RecipeSchemaRegistry) event;
            var thaumaturge = registry.namespace("thaumaturge");
            registry.register(ATRecipeSerializers.PULVIS.getId(), thaumaturge.getRegisteredOrThrow("dust_trigger_multiblock").schema);
            registry.register(ATRecipeSerializers.LIMIT_INFUSION.getId(), thaumaturge.getRegisteredOrThrow("infusion").schema);
            return null;
        });
    }
}
