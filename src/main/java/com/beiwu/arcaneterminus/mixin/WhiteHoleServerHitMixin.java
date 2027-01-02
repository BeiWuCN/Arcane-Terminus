package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.IridescentWhiteHoleBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class WhiteHoleServerHitMixin {
    @Shadow
    public ServerPlayer player;

    @Redirect(method = "handleUseItemOn",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/BlockHitResult;getLocation()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 arcaneTerminus$allowWhiteHoleOuterHit(BlockHitResult hit) {
        Vec3 location = hit.getLocation();
        BlockPos pos = hit.getBlockPos();
        if (!(player.level().getBlockState(pos).getBlock() instanceof IridescentWhiteHoleBlock)) return location;
        Vec3 center = Vec3.atCenterOf(pos);
        return new Vec3(
                Mth.clamp(location.x, center.x - 1.0, center.x + 1.0),
                Mth.clamp(location.y, center.y - 1.0, center.y + 1.0),
                Mth.clamp(location.z, center.z - 1.0, center.z + 1.0));
    }
}
