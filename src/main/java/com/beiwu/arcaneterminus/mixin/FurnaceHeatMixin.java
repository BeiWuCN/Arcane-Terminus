package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.BlazeGolemHeat;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class FurnaceHeatMixin {
    @Shadow int cookingTotalTime;

    @ModifyExpressionValue(method = "serverTick", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, ordinal = 0,
            target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;cookingProgress:I"))
    private static int arcaneTerminus$stoke(int progress, @Local(argsOnly = true) AbstractFurnaceBlockEntity furnace) {
        int total = ((FurnaceHeatMixin) (Object) furnace).cookingTotalTime;
        return progress + BlazeGolemHeat.bonus(furnace, total - progress);
    }
}
