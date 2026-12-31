package com.beiwu.arcaneterminus.mixin;

import committee.nova.mods.avaritia.core.chest.ChestHandler;
import committee.nova.mods.avaritia.core.chest.ServerChestHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ServerChestHandler.class, remap = false)
abstract class InfinityChestStorageMixin extends ChestHandler {
    @Unique private ListTag arcaneTerminus$unavailable;

    @Inject(method = "initialize", at = @At("HEAD"))
    private void arcaneTerminus$reset(CompoundTag data, CallbackInfo ci) {
        arcaneTerminus$unavailable = null;
    }

    // One absent item otherwise disables persistence for every channel in the server manager.
    @ModifyArg(method = "initialize", at = @At(value = "INVOKE",
            target = "Lcommittee/nova/mods/avaritia/core/chest/ServerChestHandler;loadCurrentItems(Lnet/minecraft/nbt/ListTag;Lcom/mojang/serialization/DynamicOps;)V"))
    private ListTag arcaneTerminus$keepMissingItems(ListTag items) {
        ListTag known = null;
        for (int i = 0; i < items.size(); i++) {
            var entry = items.getCompound(i);
            var id = ResourceLocation.tryParse(entry.getString("id"));
            if (id != null && entry.getLong("realCount") > 0 && !BuiltInRegistries.ITEM.containsKey(id)) {
                if (known == null) {
                    known = new ListTag();
                    known.addAll(items.subList(0, i));
                    arcaneTerminus$unavailable = new ListTag();
                }
                arcaneTerminus$unavailable.add(entry.copy());
            } else if (known != null) {
                known.add(entry);
            }
        }
        return known == null ? items : known;
    }

    @Inject(method = "buildData", at = @At("RETURN"))
    private void arcaneTerminus$restoreMissingItems(CallbackInfoReturnable<CompoundTag> cir) {
        if (arcaneTerminus$unavailable != null) {
            var items = cir.getReturnValue().getList("items", Tag.TAG_COMPOUND);
            items.addAll(arcaneTerminus$unavailable.copy());
        }
    }

    @Override
    public boolean isEmpty() {
        return arcaneTerminus$unavailable == null && super.isEmpty();
    }
}
