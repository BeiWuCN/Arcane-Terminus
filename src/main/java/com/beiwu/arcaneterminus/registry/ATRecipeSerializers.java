package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.recipe.LimitMatrixInfusionRecipe;
import com.beiwu.arcaneterminus.recipe.NineRealmsRecipe;
import com.beiwu.arcaneterminus.recipe.PulvisDustTriggerMultiblockRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ATRecipeSerializers {
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, ArcaneTerminus.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, ArcaneTerminus.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<PulvisDustTriggerMultiblockRecipe>> PULVIS =
            register("pulvis_dust_trigger_multiblock", PulvisDustTriggerMultiblockRecipe.SERIALIZER);
    public static final DeferredHolder<RecipeType<?>, RecipeType<LimitMatrixInfusionRecipe>> LIMIT_INFUSION =
            register("limit_matrix_infusion", LimitMatrixInfusionRecipe.SERIALIZER);

    public static final DeferredHolder<RecipeType<?>, RecipeType<NineRealmsRecipe>> STELLAR =
            register("nine_realms_stellar", NineRealmsRecipe.STELLAR);
    public static final DeferredHolder<RecipeType<?>, RecipeType<NineRealmsRecipe>> BLACK_HOLE =
            register("nine_realms_black_hole", NineRealmsRecipe.BLACK_HOLE);

    private static <T extends Recipe<?>> DeferredHolder<RecipeType<?>, RecipeType<T>> register(
            String name, RecipeSerializer<T> serializer) {
        SERIALIZERS.register(name, () -> serializer);
        return TYPES.register(name, () -> RecipeType.simple(ArcaneTerminus.identifier(name)));
    }

    private ATRecipeSerializers() {}
}
