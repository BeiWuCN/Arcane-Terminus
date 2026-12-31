package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.api.golems.seals.ISealBehavior;
import com.leclowndu93150.thaumaturge.api.golems.seals.ISealEntity;
import com.leclowndu93150.thaumaturge.content.golem.seals.SealEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SealEntity.class)
public abstract class OmnisealMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/api/golems/seals/ISealBehavior;tick(Lnet/minecraft/server/level/ServerLevel;Lcom/leclowndu93150/thaumaturge/api/golems/seals/ISealEntity;)V"))
    private void arcaneTerminus$dispatch(ISealBehavior work, ServerLevel level, ISealEntity seal, Operation<Void> original) {
        var id = ((SealEntity) (Object) this).typeId();
        int cycles = id.getNamespace().equals(ArcaneTerminus.MODID) && id.getPath().startsWith("omniseal_") ? 5 : 1;
        for (int i = 0; i < cycles; i++) original.call(work, level, seal);
    }
}
