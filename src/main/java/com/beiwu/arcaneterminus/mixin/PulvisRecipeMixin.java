package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.registry.ATItems;
import com.beiwu.arcaneterminus.registry.ATRecipeSerializers;
import com.leclowndu93150.thaumaturge.api.recipe.DustTrigger;
import com.leclowndu93150.thaumaturge.api.recipe.DustTriggerInput;
import com.leclowndu93150.thaumaturge.content.item.SalisMundusItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(SalisMundusItem.class)
public abstract class PulvisRecipeMixin {
    @WrapOperation(method = "useOn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"))
    private Optional<RecipeHolder<DustTrigger>> arcaneTerminus$findPulvisRecipe(
            RecipeManager recipes, RecipeType<?> type, RecipeInput input, Level level,
            Operation<Optional<RecipeHolder<DustTrigger>>> original) {
        if (input instanceof DustTriggerInput dust && dust.dust().is(ATItems.PULVIS_PHILOSOPHORUM)) {
            var match = recipes.getRecipeFor(ATRecipeSerializers.PULVIS.get(), dust, level);
            if (match.isPresent()) {
                var holder = match.get();
                return Optional.of(new RecipeHolder<>(holder.id(), holder.value()));
            }
        }
        return original.call(recipes, type, input, level);
    }
}
