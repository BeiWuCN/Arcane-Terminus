package com.beiwu.arcaneterminus.recipe;

import com.beiwu.arcaneterminus.registry.ATRecipeSerializers;
import com.leclowndu93150.thaumaturge.content.recipe.SimpleRecipeSerializer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public record NineRealmsRecipe(boolean collapsed, Ingredient ingredient, int count, ItemStack result)
        implements Recipe<SingleRecipeInput> {
    public static final int MAX_INPUT = 9000;
    public static final RecipeSerializer<NineRealmsRecipe> STELLAR = serializer(false);
    public static final RecipeSerializer<NineRealmsRecipe> BLACK_HOLE = serializer(true);

    public NineRealmsRecipe {
        if (count < 1 || count > MAX_INPUT || result.isEmpty() || result.getCount() > result.getMaxStackSize()) {
            throw new IllegalArgumentException("Invalid Nine Realms Furnace recipe quantities");
        }
    }

    private static RecipeSerializer<NineRealmsRecipe> serializer(boolean collapsed) {
        return new SimpleRecipeSerializer<>(
                RecordCodecBuilder.mapCodec(instance -> instance.group(
                        Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(NineRealmsRecipe::ingredient),
                        Codec.intRange(1, MAX_INPUT).optionalFieldOf("count", 1).forGetter(NineRealmsRecipe::count),
                        ItemStack.STRICT_CODEC.fieldOf("result").forGetter(NineRealmsRecipe::result)
                ).apply(instance, (input, amount, output) -> new NineRealmsRecipe(collapsed, input, amount, output))),
                StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, NineRealmsRecipe::ingredient,
                        ByteBufCodecs.VAR_INT, NineRealmsRecipe::count, ItemStack.STREAM_CODEC, NineRealmsRecipe::result,
                        (input, amount, output) -> new NineRealmsRecipe(collapsed, input, amount, output)));
    }

    public static RecipeType<NineRealmsRecipe> type(boolean collapsed) {
        return (collapsed ? ATRecipeSerializers.BLACK_HOLE : ATRecipeSerializers.STELLAR).get();
    }

    public static NineRealmsRecipe find(Level level, ItemStack stack, boolean collapsed) {
        return level.getRecipeManager().getRecipeFor(type(collapsed), new SingleRecipeInput(stack), level)
                .map(holder -> holder.value()).orElse(null);
    }

    @Override public boolean matches(SingleRecipeInput input, Level level) { return ingredient.test(input.item()); }
    @Override public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) { return result.copy(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return result.copy(); }
    @Override public boolean canCraftInDimensions(int width, int height) { return width > 0 && height > 0; }
    @Override public boolean isSpecial() { return true; }
    @Override public NonNullList<Ingredient> getIngredients() { return NonNullList.of(Ingredient.EMPTY, ingredient); }
    @Override public RecipeSerializer<NineRealmsRecipe> getSerializer() { return collapsed ? BLACK_HOLE : STELLAR; }
    @Override public RecipeType<NineRealmsRecipe> getType() { return type(collapsed); }
}
