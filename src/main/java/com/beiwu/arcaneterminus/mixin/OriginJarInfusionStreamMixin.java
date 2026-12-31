package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.OriginJarBlockEntity;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import com.leclowndu93150.thaumaturge.content.infusion.EssentiaSources;
import com.leclowndu93150.thaumaturge.network.effect.ClientboundStreamEffectPayload;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EssentiaSources.class)
public abstract class OriginJarInfusionStreamMixin {
    @Shadow @Final private BlockPos owner;
    @Unique private long arcaneTerminus$nextOriginJarPulse = Long.MIN_VALUE;

    @WrapOperation(method = "stream", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/effect/EffectDispatch;spawnEssentiaStream(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;IIIFID)V"))
    private void arcaneTerminus$sendOriginJarPulse(ServerLevel level, Vec3 from, Vec3 to,
                                                  int color, int type, int seed, float scale,
                                                  int duration, double drift, Operation<Void> original) {
        if (!(level.getBlockEntity(owner) instanceof BlockEntityInfusionMatrix matrix)
                || !(level.getBlockEntity(BlockPos.containing(from)) instanceof OriginJarBlockEntity)) {
            original.call(level, from, to, color, type, seed, scale, duration, drift);
            return;
        }

        // The drain effect is dispatched before the matrix deducts this successful draw.
        long remaining = matrix.remainingEssentia().entries().stream()
                .mapToLong(entry -> entry.amount())
                .sum();
        if (remaining - 1 <= 10) return;

        // The upstream tracker waits for a quiet tick. Continuous drains keep postponing it.
        long now = level.getGameTime();
        if (now < arcaneTerminus$nextOriginJarPulse) return;
        arcaneTerminus$nextOriginJarPulse = now + 5;

        // The native curve retracts one segment per tick and extends by at least five
        // per pulse. Match those rates while supplying the altar.
        var payload = ClientboundStreamEffectPayload.essentia(
                from.x, from.y, from.z, to.x, to.y, to.z, color, seed, scale, 5, drift);
        PacketDistributor.sendToPlayersNear(level, null, from.x, from.y, from.z, 64, payload);
    }
}
