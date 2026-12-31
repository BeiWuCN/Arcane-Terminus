package com.beiwu.arcaneterminus.mixin.client;

import com.leclowndu93150.thaumaturge.client.taint.TaintEnvironmentClientEvents;
import committee.nova.mods.avaritia.init.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TaintEnvironmentClientEvents.class)
abstract class TaintEnvironmentClientEventsMixin {
    @Inject(method = "onFog", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$clearTaintFog(ViewportEvent.RenderFog event, CallbackInfo ci) {
        var player = Minecraft.getInstance().player;
        if (player != null && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.infinity_helmet.get())) {
            ci.cancel();
        }
    }
}
