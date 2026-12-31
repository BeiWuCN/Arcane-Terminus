package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.BlazeGolemHeat;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntitySmelter;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEntitySmelter.class)
public abstract class SmelterHeatMixin {
    @ModifyExpressionValue(method = "serverTick", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, ordinal = 0,
            target = "Lcom/leclowndu93150/thaumaturge/content/essentia/smeltery/BlockEntitySmelter;cookElapsed:I"))
    private int arcaneTerminus$stoke(int progress) {
        var smelter = (BlockEntitySmelter) (Object) this;
        return progress + BlazeGolemHeat.bonus(smelter, smelter.cookTarget - progress);
    }
}
