package com.beiwu.arcaneterminus.network;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.registry.ATDataComponents.UrnFlux;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record UrnReleasePayload(BlockPos urn, int directions, int wispCount) implements CustomPacketPayload {
    public static final int MAX_WISPS = 32;
    public static final Type<UrnReleasePayload> TYPE = new Type<>(ArcaneTerminus.identifier("urn_release"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UrnReleasePayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, UrnReleasePayload::urn,
            ByteBufCodecs.VAR_INT, UrnReleasePayload::directions,
            ByteBufCodecs.VAR_INT, UrnReleasePayload::wispCount, UrnReleasePayload::new);

    public static UrnReleasePayload fromStorage(BlockPos urn, int directions, UrnFlux stored) {
        double flux = stored.whole() + stored.fraction();
        int count = (int) Math.round(2 * Math.log1p(flux / 16) / Math.log(2));
        return new UrnReleasePayload(urn, directions, Math.clamp(count, 1, MAX_WISPS));
    }

    @Override
    public Type<UrnReleasePayload> type() {
        return TYPE;
    }
}
