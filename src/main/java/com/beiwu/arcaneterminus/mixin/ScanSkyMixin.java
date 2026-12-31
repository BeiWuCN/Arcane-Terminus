package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.item.SibylLeafItem;
import com.leclowndu93150.thaumaturge.content.research.scan.ScanSky;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ScanSky.class)
public abstract class ScanSkyMixin {
    @Inject(method = "consume", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$reuseLeafPaper(Player player, Item item, CallbackInfoReturnable<Boolean> cir) {
        if (SibylLeafItem.substitutesFor(player, item)) {
            cir.setReturnValue(true);
        }
    }
}
