package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.BlazeGolemHeat;
import com.leclowndu93150.thaumaturge.api.golems.IGolemAPI;
import com.leclowndu93150.thaumaturge.content.golem.seals.behavior.ProvideBehavior;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ProvideBehavior.class)
public abstract class GolemSupplyMixin {
    @WrapOperation(method = "handOver", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/api/items/InvHelper;insertStack(Lnet/neoforged/neoforge/items/IItemHandler;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack arcaneTerminus$stoke(IItemHandler inventory, ItemStack stack, boolean simulate,
            Operation<ItemStack> original, @Local(argsOnly = true) ServerLevel level,
            @Local(argsOnly = true) IGolemAPI golem, @Local(argsOnly = true) BlockPos pos) {
        int offered = stack.getCount();
        ItemStack refused = original.call(inventory, stack, simulate);
        if (!simulate && refused.getCount() < offered) BlazeGolemHeat.deliver(level, pos, golem);
        return refused;
    }
}
