package com.beiwu.arcaneterminus.mixin;

import com.leclowndu93150.thaumaturge.content.entity.EntityFluxRift;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.leclowndu93150.thaumaturge.content.entity.RiftCollapse")
abstract class RiftCollapseMixin {
    @WrapOperation(method = "dropLoot", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/entity/EntityFluxRift;spawnAtLocation(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/item/ItemEntity;"))
    private ItemEntity arcaneTerminus$dropVoidMetal(EntityFluxRift rift, ItemStack stack, Operation<ItemEntity> original) {
        if (!stack.is(TTItems.VOID_SEED.get()) || !rift.getPersistentData().getBoolean("arcane_terminus:paradox_collapse")) {
            return original.call(rift, stack);
        }
        ItemEntity reward = original.call(rift, new ItemStack(TTBlocks.METAL_VOID_BLOCK.get(), stack.getCount()));
        if (reward != null) reward.getPersistentData().putBoolean("arcane_terminus:rift_reward", true);
        return reward;
    }
}
