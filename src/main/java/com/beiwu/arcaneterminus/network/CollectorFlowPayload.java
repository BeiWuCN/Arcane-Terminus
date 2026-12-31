package com.beiwu.arcaneterminus.network;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CollectorFlowPayload(BlockPos node, BlockPos collector) implements CustomPacketPayload {
    public static final Type<CollectorFlowPayload> TYPE = new Type<>(ArcaneTerminus.identifier("collector_flow"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CollectorFlowPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, CollectorFlowPayload::node,
            BlockPos.STREAM_CODEC, CollectorFlowPayload::collector, CollectorFlowPayload::new);

    @Override
    public Type<CollectorFlowPayload> type() {
        return TYPE;
    }
}
