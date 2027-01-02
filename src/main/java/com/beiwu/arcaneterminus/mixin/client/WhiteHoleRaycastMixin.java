package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.client.WhiteHoleRaycast;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class WhiteHoleRaycastMixin {
    @Inject(method = "pick(DFZ)Lnet/minecraft/world/phys/HitResult;", at = @At("RETURN"), cancellable = true)
    private void arcaneTerminus$pickWhiteHole(double reach, float partialTicks, boolean hitFluids,
                                              CallbackInfoReturnable<HitResult> callback) {
        Entity entity = (Entity) (Object) this;
        if (!entity.level().isClientSide || !(callback.getReturnValue() instanceof BlockHitResult hit)) return;
        Vec3 from = entity.getEyePosition(partialTicks);
        Vec3 to = from.add(entity.getViewVector(partialTicks).scale(reach));
        BlockHitResult replaced = WhiteHoleRaycast.redirect(entity.level(), from, to, hit);
        if (replaced != hit) callback.setReturnValue(replaced);
    }
}
