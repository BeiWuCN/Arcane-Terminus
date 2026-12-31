package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.compat.ClaimProtection;
import com.beiwu.arcaneterminus.entity.ParadoxBlackHoleEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import committee.nova.mods.avaritia.common.entity.GapingVoidEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(targets = "committee.nova.mods.avaritia.common.entity.BlackHoleSuction")
public abstract class BlackHoleSuctionMixin {
    @ModifyExpressionValue(method = "pullNearby", at = @At(value = "INVOKE",
            target = "Lcommittee/nova/mods/avaritia/common/entity/GapingVoidEntity;blockSuctionAllowed(Lnet/minecraft/server/level/ServerLevel;)Z"))
    private boolean arcaneTerminus$skipParadoxBlockSweep(boolean allowed, @Local(argsOnly = true) GapingVoidEntity hole) {
        return allowed && !(hole instanceof ParadoxBlackHoleEntity);
    }

    @ModifyArg(method = "pullNearby", index = 2, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private Predicate<Entity> arcaneTerminus$leaveLivingTargetsToParadox(Predicate<Entity> predicate,
            @Local(argsOnly = true) GapingVoidEntity hole) {
        return hole instanceof ParadoxBlackHoleEntity
                ? entity -> !(entity instanceof LivingEntity) && predicate.test(entity)
                        && !(entity instanceof ItemEntity item && item.getPersistentData().getBoolean("arcane_terminus:rift_reward"))
                        && !ClaimProtection.isClaimed((net.minecraft.server.level.ServerLevel) hole.level(), entity.chunkPosition())
                : predicate;
    }
}
