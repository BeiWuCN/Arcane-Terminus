package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.client.WandResearchIcon;
import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.leclowndu93150.thaumaturge.client.render.research.EntryIconRenderer;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntryIconRenderer.class)
public abstract class WandResearchIconMixin {
    @ModifyReturnValue(method = "resolveIcon", at = @At("RETURN"))
    private static Object arcaneTerminus$wandIcon(Object original, IResearchEntry entry, long ticks) {
        var wand = WandResearchIcon.resolve(entry, entry.icons());
        return wand.isEmpty() ? original : wand;
    }
}
