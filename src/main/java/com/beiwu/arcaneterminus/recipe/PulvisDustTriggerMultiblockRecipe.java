package com.beiwu.arcaneterminus.recipe;

import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.beiwu.arcaneterminus.registry.ATRecipeSerializers;
import com.leclowndu93150.thaumaturge.api.recipe.DustTrigger;
import com.leclowndu93150.thaumaturge.api.recipe.DustTriggerInput;
import com.leclowndu93150.thaumaturge.api.recipe.DustTriggerPlacement;
import com.leclowndu93150.thaumaturge.api.recipe.ResearchGate;
import com.leclowndu93150.thaumaturge.content.recipe.SimpleRecipeSerializer;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerMultiblockRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public record PulvisDustTriggerMultiblockRecipe(DustTriggerMultiblockRecipe delegate) implements DustTrigger {
    public static final RecipeSerializer<PulvisDustTriggerMultiblockRecipe> SERIALIZER =
            new SimpleRecipeSerializer<>(
                    DustTriggerMultiblockRecipe.MAP_CODEC.xmap(
                            PulvisDustTriggerMultiblockRecipe::new, PulvisDustTriggerMultiblockRecipe::delegate),
                    DustTriggerMultiblockRecipe.STREAM_CODEC.map(
                            PulvisDustTriggerMultiblockRecipe::new, PulvisDustTriggerMultiblockRecipe::delegate));

    @Override
    public boolean matches(DustTriggerInput input, Level level) {
        return input.dust().is(ATItems.PULVIS_PHILOSOPHORUM) && delegate.matches(input, level);
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public boolean isMultiblock() {
        return true;
    }

    @Override
    public DustTriggerPlacement findPlacement(DustTriggerInput input) {
        return input.dust().is(ATItems.PULVIS_PHILOSOPHORUM) ? delegate.findPlacement(input) : null;
    }

    @Override
    public void execute(DustTriggerInput input, Player player, DustTriggerPlacement placement, Direction direction) {
        if (!input.dust().is(ATItems.PULVIS_PHILOSOPHORUM) || placement == null) return;
        if (delegate.blueprintId().equals(ATBlocks.NINE_REALMS_FURNACE.getId())) {
            Direction front = direction.getAxis().isHorizontal() ? direction : player.getDirection().getOpposite();
            placement = new DustTriggerPlacement(placement.xOffset(), placement.yOffset(), placement.zOffset(), front);
        }
        delegate.execute(input, player, placement, direction);
    }

    @Override
    public List<BlockPos> sparkle(Level level, Player player, BlockPos pos, DustTriggerPlacement placement) {
        return delegate.sparkle(level, player, pos, placement);
    }

    @Override
    public Optional<ResearchGate> researchGate() {
        return delegate.researchGate();
    }

    @Override
    public ItemStack assemble(DustTriggerInput input, HolderLookup.Provider registries) {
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
    public RecipeType<PulvisDustTriggerMultiblockRecipe> getType() {
        return ATRecipeSerializers.PULVIS.get();
    }
}
