package com.beiwu.arcaneterminus.recipe;

import com.beiwu.arcaneterminus.registry.ATRecipeSerializers;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.recipe.ResearchGate;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionInput;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionJobRecipe;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.SimpleRecipeSerializer;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public record LimitMatrixInfusionRecipe(InfusionRecipe delegate) implements InfusionJobRecipe {
    public static final RecipeSerializer<LimitMatrixInfusionRecipe> SERIALIZER =
            new SimpleRecipeSerializer<>(
                    InfusionRecipe.MAP_CODEC.xmap(LimitMatrixInfusionRecipe::new, LimitMatrixInfusionRecipe::delegate),
                    InfusionRecipe.STREAM_CODEC.map(LimitMatrixInfusionRecipe::new, LimitMatrixInfusionRecipe::delegate));

    @Override
    public boolean matches(InfusionInput input, Level level) {
        return delegate.matches(input, level);
    }

    @Override public Ingredient catalyst() { return delegate.catalyst(); }
    @Override public List<Ingredient> components() { return delegate.components(); }
    @Override public AspectList aspects() { return delegate.aspects(); }
    @Override public int instability() { return delegate.instability(); }
    @Override public ItemStack resultItem() { return delegate.resultItem(); }
    @Override public boolean canCraftInDimensions(int width, int height) { return true; }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean showNotification() { return false; }

    @Override
    public Optional<ResearchGate> researchGate() {
        return delegate.researchGate();
    }

    @Override
    public ItemStack assemble(InfusionInput input, HolderLookup.Provider registries) {
        return delegate.assemble(input, registries);
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return delegate.getResultItem(registries);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<LimitMatrixInfusionRecipe> getType() {
        return ATRecipeSerializers.LIMIT_INFUSION.get();
    }
}
