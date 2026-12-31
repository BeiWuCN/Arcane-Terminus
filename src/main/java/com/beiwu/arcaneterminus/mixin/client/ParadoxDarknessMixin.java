package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.entity.ParadoxBlackHoleEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import committee.nova.mods.avaritia.client.AvaritiaForgeClient;
import committee.nova.mods.avaritia.common.entity.GapingVoidEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(AvaritiaForgeClient.class)
public abstract class ParadoxDarknessMixin {
    @ModifyExpressionValue(method = "calculateDarknessIntensity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private static List<GapingVoidEntity> arcaneTerminus$excludeParadox(List<GapingVoidEntity> holes) {
        if (holes.isEmpty()) return holes;
        return holes.stream().filter(hole -> !(hole instanceof ParadoxBlackHoleEntity)).toList();
    }
}
