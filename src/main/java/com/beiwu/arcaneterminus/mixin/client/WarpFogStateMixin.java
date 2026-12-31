package com.beiwu.arcaneterminus.mixin.client;

import com.leclowndu93150.thaumaturge.client.warp.WarpFogState;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import committee.nova.mods.avaritia.init.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WarpFogState.class)
abstract class WarpFogStateMixin {
    @ModifyReturnValue(method = "visibleIntensity", at = @At("RETURN"))
    private static float arcaneTerminus$clearMist(float intensity) {
        var player = Minecraft.getInstance().player;
        return intensity > 0 && player != null && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.infinity_helmet.get())
                ? 0 : intensity;
    }
}
