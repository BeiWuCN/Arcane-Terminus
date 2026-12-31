package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.item.AegisGirdleItem;
import com.leclowndu93150.thaumaturge.content.equipment.runic.RunicShielding;
import com.leclowndu93150.thaumaturge.registry.TTAttachments;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RunicShielding.class)
public abstract class RunicShieldingMixin {
    @Inject(method = "tick", at = @At(value = "FIELD", ordinal = 0,
            target = "Lcom/leclowndu93150/thaumaturge/content/equipment/runic/RunicShieldState;maxCharge:I"))
    private static void arcaneTerminus$primeGirdleShield(ServerPlayer player, CallbackInfo ci) {
        AegisGirdleItem.refillDepletedShield(player, player.getData(TTAttachments.RUNIC_SHIELD));
    }

    @ModifyVariable(method = "tick", at = @At("STORE"), ordinal = 0)
    private static float arcaneTerminus$freeRecharge(float visCost, ServerPlayer player) {
        return AegisGirdleItem.isEquipped(player) ? 0.0F : visCost;
    }
}
