package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.entity.ParadoxBlackHoleEntity;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import committee.nova.mods.avaritia.common.entity.GapingVoidEntity;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GapingVoidEntity.class)
public abstract class ParadoxSoundMixin {
    @WrapWithCondition(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;playSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private boolean arcaneTerminus$playVoidSound(ServerLevel level, Player player, double x, double y, double z,
                                                 Holder<SoundEvent> sound, SoundSource source, float volume, float pitch) {
        return !((Object) this instanceof ParadoxBlackHoleEntity);
    }
}
