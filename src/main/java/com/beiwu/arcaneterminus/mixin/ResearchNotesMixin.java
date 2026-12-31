package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.item.SibylLeafItem;
import com.leclowndu93150.thaumaturge.content.research.note.ResearchNotes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ResearchNotes.class)
public abstract class ResearchNotesMixin {
    @Inject(method = "hasItem", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$hasLeafPaper(Player player, Item item, CallbackInfoReturnable<Boolean> cir) {
        if (SibylLeafItem.substitutesFor(player, item)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "consumeItem", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$keepLeafPaper(Player player, Item item, CallbackInfo ci) {
        if (SibylLeafItem.substitutesFor(player, item)) {
            ci.cancel();
        }
    }
}
