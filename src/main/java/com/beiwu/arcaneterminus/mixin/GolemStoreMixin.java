package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.BlazeGolemHeat;
import com.leclowndu93150.thaumaturge.api.golems.IGolemAPI;
import com.leclowndu93150.thaumaturge.api.golems.seals.SealPos;
import com.leclowndu93150.thaumaturge.content.golem.seals.behavior.StoreBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StoreBehavior.class)
public abstract class GolemStoreMixin {
    @Inject(method = "deliver", at = @At("RETURN"))
    private static void arcaneTerminus$stoke(Level level, IGolemAPI golem, SealPos at, IItemHandler inventory,
            ItemStack load, CallbackInfoReturnable<Integer> cir) {
        if (inventory != null && cir.getReturnValueI() > 0 && level instanceof ServerLevel server) {
            BlazeGolemHeat.deliver(server, at.pos(), golem);
        }
    }
}
