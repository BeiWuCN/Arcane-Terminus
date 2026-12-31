package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.item.InfinityWands;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemWand.class)
public abstract class InfinityWandMixin {
    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$prismaticName(ItemStack stack, CallbackInfoReturnable<Component> cir) {
        if (InfinityWands.isInfinityNeutronium(stack)) cir.setReturnValue(InfinityWands.prismaticName());
    }

    @Inject(method = "visCostFactor", at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$infinitySpellCost(ItemStack stack, Player player, boolean crafting,
                                              CallbackInfoReturnable<Float> cir) {
        if (InfinityWands.hasInfinityCap(stack)) cir.setReturnValue(0.01F);
    }

    @ModifyExpressionValue(method = "appendHoverText", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/wands/WandVisNumbers;format(I)Ljava/lang/String;"),
            require = 2)
    private String arcaneTerminus$visAmount(String amount, ItemStack stack) {
        return InfinityWands.visReadout(stack, amount);
    }
}
