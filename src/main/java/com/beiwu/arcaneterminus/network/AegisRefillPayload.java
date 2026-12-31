package com.beiwu.arcaneterminus.network;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record AegisRefillPayload(ResourceLocation dimension, long gameTime) implements CustomPacketPayload {
    public static final Type<AegisRefillPayload> TYPE = new Type<>(ArcaneTerminus.identifier("aegis_refill"));
    static final StreamCodec<RegistryFriendlyByteBuf, AegisRefillPayload> CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, AegisRefillPayload::dimension,
            ByteBufCodecs.VAR_LONG, AegisRefillPayload::gameTime, AegisRefillPayload::new);

    @Override
    public Type<AegisRefillPayload> type() {
        return TYPE;
    }
}
