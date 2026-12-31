package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.registry.ATGolems;
import com.leclowndu93150.thaumaturge.content.golem.EntityThaumaturgeGolem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.leclowndu93150.thaumaturge.content.golem.EntityThaumaturgeGolem$GolemFlyingMoveControl")
public abstract class InfinityGolemFlightMixin {
    @Shadow @Final private EntityThaumaturgeGolem golem;

    @Inject(method = "tick", at = @At("HEAD"))
    private void arcaneTerminus$hover(CallbackInfo ci) {
        if (golem.getMoveControl().hasWanted() || golem.properties().material() != ATGolems.INFINITY.get()) return;
        Vec3 motion = golem.getDeltaMovement();
        if (motion.lengthSqr() > 0) golem.setDeltaMovement(motion.scale(0.25));
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/golem/GolemFlightSteering;desiredDelta(Lnet/minecraft/world/phys/Vec3;D)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 arcaneTerminus$steer(Vec3 offset, double speed, Operation<Vec3> original) {
        if (golem.properties().material() != ATGolems.INFINITY.get()) return original.call(offset, speed);
        double cruise = Math.min(0.90, speed * 1.1);
        double distance = offset.length();
        Vec3 desired = offset.scale(Math.min(0.55, cruise / distance));
        return desired.subtract(golem.getDeltaMovement()).scale(0.45);
    }
}
