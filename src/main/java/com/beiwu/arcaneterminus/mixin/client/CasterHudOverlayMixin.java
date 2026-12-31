package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.item.InfinityWands;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.client.hud.CasterHudOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(CasterHudOverlay.class)
public abstract class CasterHudOverlayMixin {
    // The first drawString formats stored centivis / 100; the second is spell cost.
    @ModifyArg(method = "renderDial", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I",
            ordinal = 0), index = 1)
    private static String arcaneTerminus$infiniteVisAmount(String amount) {
        var player = Minecraft.getInstance().player;
        if (player == null) return amount;
        ItemStack caster = player.getMainHandItem();
        if (!(caster.getItem() instanceof FocusCaster)) caster = player.getOffhandItem();
        return InfinityWands.visReadout(caster, amount);
    }
}
