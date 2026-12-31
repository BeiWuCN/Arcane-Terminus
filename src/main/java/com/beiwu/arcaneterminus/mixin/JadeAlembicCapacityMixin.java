package com.beiwu.arcaneterminus.mixin;

import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntityAlembic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.compat.jade.JadeEssentiaDetails", remap = false)
public abstract class JadeAlembicCapacityMixin {
    @ModifyConstant(method = "alembic", constant = @Constant(intValue = 128))
    private static int arcaneTerminus$useActualCapacity(int original, BlockEntityAlembic alembic) {
        return alembic.capacity();
    }
}
