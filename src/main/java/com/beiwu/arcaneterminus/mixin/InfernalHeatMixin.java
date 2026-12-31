package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.BlazeGolemHeat;
import com.leclowndu93150.thaumaturge.content.infernalfurnace.BlockEntityInfernalFurnace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityInfernalFurnace.class)
public abstract class InfernalHeatMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void arcaneTerminus$stoke(CallbackInfo ci) {
        var furnace = (BlockEntityInfernalFurnace) (Object) this;
        if (furnace.furnaceCookTime > 1) {
            furnace.furnaceCookTime -= BlazeGolemHeat.bonus(furnace, furnace.furnaceCookTime);
        }
    }
}
