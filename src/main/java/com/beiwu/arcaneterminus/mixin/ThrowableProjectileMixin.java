package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.entity.CausalityCollapserPearlEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

@Mixin(ThrowableProjectile.class)
public abstract class ThrowableProjectileMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getHitResultOnMoveVector(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Lnet/minecraft/world/phys/HitResult;"))
    private HitResult arcaneTerminus$hitLiquid(Entity projectile, Predicate<Entity> canHit,
                                               Operation<HitResult> original) {
        HitResult hit = original.call(projectile, canHit);
        return projectile instanceof CausalityCollapserPearlEntity pearl ? pearl.includeLiquidHit(hit) : hit;
    }
}
