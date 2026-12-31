package com.beiwu.arcaneterminus.network;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

public record MatrixFlowPayload(BlockPos matrix, long startedAt, Vec3 from, Holder<IAspect> aspect) implements CustomPacketPayload {
    static final Type<MatrixFlowPayload> TYPE = new Type<>(ArcaneTerminus.identifier("matrix_flow"));
    static final StreamCodec<RegistryFriendlyByteBuf, MatrixFlowPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, MatrixFlowPayload::matrix,
            ByteBufCodecs.VAR_LONG, MatrixFlowPayload::startedAt,
            StreamCodec.composite(ByteBufCodecs.DOUBLE, Vec3::x, ByteBufCodecs.DOUBLE, Vec3::y,
                    ByteBufCodecs.DOUBLE, Vec3::z, Vec3::new), MatrixFlowPayload::from,
            ByteBufCodecs.holderRegistry(IAspect.REGISTRY_KEY), MatrixFlowPayload::aspect, MatrixFlowPayload::new);

    @Override
    public Type<MatrixFlowPayload> type() {
        return TYPE;
    }
}
