package com.beiwu.arcaneterminus.network;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BlastCompletePayload(ResourceLocation dimension) implements CustomPacketPayload {
    public static final Type<BlastCompletePayload> TYPE = new Type<>(ArcaneTerminus.identifier("blast_complete"));
    static final StreamCodec<RegistryFriendlyByteBuf, BlastCompletePayload> CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, BlastCompletePayload::dimension, BlastCompletePayload::new);

    @Override
    public Type<BlastCompletePayload> type() {
        return TYPE;
    }
}
