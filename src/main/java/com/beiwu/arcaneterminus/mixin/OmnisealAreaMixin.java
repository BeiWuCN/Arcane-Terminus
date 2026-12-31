package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.registry.ATGolems;
import com.leclowndu93150.thaumaturge.api.golems.seals.ISealEntity;
import com.leclowndu93150.thaumaturge.api.golems.seals.SealArea;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SealArea.class)
public abstract class OmnisealAreaMixin {
    // TT's centered axes have odd widths. Include one extra cell on the negative side at maximum.
    @WrapOperation(method = "cell", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/api/golems/seals/SealArea;span(II)I"))
    private static int arcaneTerminus$span(int size, int step, Operation<Integer> original,
                                          @Local(argsOnly = true) ISealEntity seal) {
        if (step == 0 && size == ATGolems.SEAL_SPAN / 2 && ATGolems.isOmniseal(seal)) return ATGolems.SEAL_SPAN;
        return original.call(size, step);
    }

    @ModifyReturnValue(method = "bounds", at = @At("RETURN"))
    private static AABB arcaneTerminus$bounds(AABB bounds, ISealEntity seal) {
        if (!ATGolems.isOmniseal(seal)) return bounds;
        var face = seal.pos().face();
        int width = ATGolems.SEAL_SPAN - 1;
        return bounds.expandTowards(
                face.getStepX() == 0 && bounds.getXsize() == width ? -1 : 0,
                face.getStepY() == 0 && bounds.getYsize() == width ? -1 : 0,
                face.getStepZ() == 0 && bounds.getZsize() == width ? -1 : 0);
    }
}
