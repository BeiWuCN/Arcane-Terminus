package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.leclowndu93150.thaumaturge.api.research.ResearchRequirement;
import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ResearchManager.class)
public abstract class ResearchManagerMixin {
    @WrapWithCondition(method = "consume", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/research/ResearchManager;removeMatching(Lnet/minecraft/world/entity/player/Inventory;Lcom/leclowndu93150/thaumaturge/api/research/ResearchRequirement;)V"))
    private static boolean arcaneTerminus$shouldConsume(Inventory inventory, ResearchRequirement requirement,
                                                        @Local(argsOnly = true) IResearchEntry entry) {
        return !entry.category().is(ArcaneTerminus.identifier("arcane_terminus"));
    }
}
