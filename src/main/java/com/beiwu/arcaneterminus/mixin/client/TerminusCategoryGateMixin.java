package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.api.capability.PlayerResearch;
import com.leclowndu93150.thaumaturge.api.research.IResearchCategory;
import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.leclowndu93150.thaumaturge.client.screen.research.ThaumonomiconBrowserScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ThaumonomiconBrowserScreen.class)
public class TerminusCategoryGateMixin {
    private static final ResourceLocation TERMINUS_CATEGORY =
            ResourceLocation.fromNamespaceAndPath(ArcaneTerminus.MODID, "arcane_terminus");
    private static final String THAUMATURGE_NAMESPACE = "thaumaturge";

    @Unique
    private Boolean arcaneTerminus$terminusGate;

    @Inject(method = "isCategoryUnlocked", at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$gateTerminusCategory(
            PlayerResearch knowledge, Holder.Reference<IResearchCategory> ref, CallbackInfoReturnable<Boolean> cir) {
        if (!TERMINUS_CATEGORY.equals(ref.key().location())) {
            return;
        }
        if (this.arcaneTerminus$terminusGate == null) {
            this.arcaneTerminus$terminusGate = this.arcaneTerminus$computeTerminusGate(knowledge);
        }
        cir.setReturnValue(this.arcaneTerminus$terminusGate);
    }

    @Unique
    private boolean arcaneTerminus$computeTerminusGate(PlayerResearch knowledge) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return false;
        }
        var lookup = minecraft.level.registryAccess().lookup(IResearchEntry.REGISTRY_KEY).orElse(null);
        if (lookup == null) {
            return false;
        }
        for (Holder.Reference<IResearchEntry> holder : lookup.listElements().toList()) {
            ResourceLocation id = holder.key().location();
            if (!THAUMATURGE_NAMESPACE.equals(id.getNamespace())) {
                continue;
            }
            if (!knowledge.hasCompleted(id)) {
                return false;
            }
        }
        return true;
    }
}
