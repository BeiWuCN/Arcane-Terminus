package com.beiwu.arcaneterminus.mixin.client;

import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockEntityInfusionMatrix.class)
public interface MatrixCraftTimeAccessor {
    @Accessor("craftStartedAt")
    long arcaneTerminus$craftStartedAt();
}
