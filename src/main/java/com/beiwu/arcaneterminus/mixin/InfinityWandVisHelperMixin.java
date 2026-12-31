package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.compat.gauntlet.GauntletTier;
import com.beiwu.arcaneterminus.item.InfinityWands;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WandVisHelper.class)
public abstract class InfinityWandVisHelperMixin {
    @Inject(method = "getMaxVis", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$gauntletCapacity(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        var tier = GauntletTier.of(stack);
        if (tier != null) cir.setReturnValue(tier.capacity() * 100);
    }

    @Inject(method = "getConsumptionModifier", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$infinityAspectCost(ItemStack stack, Player player, ResourceKey<IAspect> aspect,
                                                      boolean crafting, CallbackInfoReturnable<Float> cir) {
        var tier = GauntletTier.of(stack);
        if (tier != null && !crafting) {
            cir.setReturnValue(tier.costModifier());
        } else if (InfinityWands.hasInfinityCap(stack)) cir.setReturnValue(0.01F);
    }

    @Inject(method = "scaledCost", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$infinityCentivis(ItemStack stack, Player player, ResourceKey<IAspect> aspect,
                                                        int base, boolean crafting, CallbackInfoReturnable<Long> cir) {
        var tier = GauntletTier.of(stack);
        if (tier != null && !crafting) {
            cir.setReturnValue((long) tier.visCost(base));
        } else if (InfinityWands.hasInfinityCap(stack)) {
            // Multiplying by 0.01F in double precision would truncate a 100-centivis charge to zero.
            cir.setReturnValue(base / 100L);
        }
    }
}
