package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.registry.ATGolems;
import com.leclowndu93150.thaumaturge.content.golem.seals.MenuSealBase;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(MenuSealBase.class)
public abstract class OmnisealMenuMixin {
    @ModifyConstant(method = "handleButton", constant = @Constant(intValue = 8), require = 3)
    private int arcaneTerminus$areaLimit(int original, Player player, int id) {
        var seal = ((MenuSealBase) (Object) this).seal();
        if (!ATGolems.isOmniseal(seal)) return original;
        var axis = switch (id - MenuSealBase.BUTTON_AREA_BASE) {
            case 1 -> Direction.Axis.Y;
            case 3 -> Direction.Axis.X;
            default -> Direction.Axis.Z;
        };
        return axis == seal.pos().face().getAxis() ? ATGolems.SEAL_SPAN : ATGolems.SEAL_SPAN / 2;
    }
}
