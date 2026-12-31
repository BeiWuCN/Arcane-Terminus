package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntityAlembic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(BlockEntityAlembic.class)
public abstract class NeutroniumAlembicCapacityMixin {
    @ModifyConstant(method = {"capacity", "canStart", "doAddToContainer", "loadAdditional",
            "applyImplicitComponents", "setAspects"}, constant = @Constant(intValue = 128),
            require = 6, remap = false)
    private int arcaneTerminus$expandCapacity(int original) {
        BlockEntityAlembic alembic = (BlockEntityAlembic) (Object) this;
        return alembic.getBlockState().is(ATBlocks.NEUTRONIUM_ALEMBIC.get()) ? Integer.MAX_VALUE : original;
    }
}
