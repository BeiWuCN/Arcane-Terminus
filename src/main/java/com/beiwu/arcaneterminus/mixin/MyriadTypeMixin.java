package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.BlockEntityThaumatorium;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.BlockEntityThaumatoriumTop;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BlockEntityThaumatorium.class, BlockEntityThaumatoriumTop.class})
public abstract class MyriadTypeMixin {
    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE",
            ordinal = 0, target = "Lnet/neoforged/neoforge/registries/DeferredHolder;get()Ljava/lang/Object;"))
    private static Object arcaneTerminus$towerType(Object type, BlockPos pos, BlockState state) {
        if (state.is(ATBlocks.MYRIAD_THAUMATORIUM.get())) return ATBlockEntities.MYRIAD_THAUMATORIUM.get();
        if (state.is(ATBlocks.MYRIAD_THAUMATORIUM_TOP.get())) return ATBlockEntities.MYRIAD_THAUMATORIUM_TOP.get();
        return type;
    }
}
