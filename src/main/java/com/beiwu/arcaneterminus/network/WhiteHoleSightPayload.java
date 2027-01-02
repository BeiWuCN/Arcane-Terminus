package com.beiwu.arcaneterminus.network;

import com.beiwu.arcaneterminus.block.IridescentWhiteHoleBlockEntity;
import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATCriteria;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public record WhiteHoleSightPayload(ResourceLocation dimension, BlockPos source, float scale, int clearance)
        implements CustomPacketPayload {
    public static final Type<WhiteHoleSightPayload> TYPE = new Type<>(ArcaneTerminus.identifier("white_hole_sight"));
    static final StreamCodec<RegistryFriendlyByteBuf, WhiteHoleSightPayload> CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, WhiteHoleSightPayload::dimension,
            BlockPos.STREAM_CODEC, WhiteHoleSightPayload::source,
            ByteBufCodecs.FLOAT, WhiteHoleSightPayload::scale,
            ByteBufCodecs.VAR_INT, WhiteHoleSightPayload::clearance, WhiteHoleSightPayload::new);

    public static final double RADIUS = 0.375;
    public static final float BASE_SCALE = 4F;

    @Override
    public Type<WhiteHoleSightPayload> type() {
        return TYPE;
    }

    public static boolean isRaised(net.minecraft.world.level.BlockGetter level, BlockPos source) {
        return level.getBlockState(source.below(2)).is(Blocks.REDSTONE_BLOCK)
                || level.getBlockState(source.below()).is(Blocks.REDSTONE_BLOCK);
    }

    public static double lift(float scale, int clearance) {
        return 0.5 + clearance + RADIUS * scale;
    }

    public static boolean lookingAt(Player player, Vec3 center, float scale) {
        Vec3 offset = center.subtract(player.getEyePosition());
        double distance = offset.dot(player.getLookAngle());
        double radius = RADIUS * scale;
        return distance > 0 && distance <= 100 && offset.lengthSqr() - distance * distance <= radius * radius;
    }

    public void check(ServerPlayer player) {
        var level = player.serverLevel();
        if (!player.isAlive() || player.isSpectator() || !player.isScoping()
                || !level.dimension().location().equals(dimension)
                || !Float.isFinite(scale) || scale < 1 || scale > WhiteHoleSettings.MAX_SCALE || clearance < 0 || clearance > 256
                || !level.isInWorldBounds(source) || !level.hasChunkAt(source)
                || !level.getBlockState(source).is(ATBlocks.IRIDESCENT_WHITE_HOLE.get())) return;

        if (!(level.getBlockEntity(source) instanceof IridescentWhiteHoleBlockEntity hole)) return;
        boolean raised = isRaised(level, source);
        if (scale != (raised ? hole.settings().scale() : BASE_SCALE)
                || clearance != (raised ? hole.settings().clearance() : 0)) return;
        Vec3 center = source.getCenter().add(0, raised ? lift(scale, clearance) : 0, 0);
        if (!lookingAt(player, center, scale)) return;
        Vec3 eye = player.getEyePosition();
        if (!level.hasChunksAt(BlockPos.containing(eye), BlockPos.containing(center))) return;
        var hit = level.clip(new ClipContext(eye, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() == HitResult.Type.MISS || (!raised && hit.getBlockPos().equals(source))) {
            ATCriteria.SPYGLASS_WHITE_HOLE.get().trigger(player);
        }
    }
}
