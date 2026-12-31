package com.beiwu.arcaneterminus.network;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.infinituscollector.InfinitusCollectorTier;
import com.beiwu.arcaneterminus.config.ATServerConfigs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public record CollectorCostsPayload(int vis, int compact, int dense) implements CustomPacketPayload {
    public static final Type<CollectorCostsPayload> TYPE = new Type<>(ArcaneTerminus.identifier("collector_costs"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CollectorCostsPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CollectorCostsPayload::vis, ByteBufCodecs.VAR_INT, CollectorCostsPayload::compact,
            ByteBufCodecs.VAR_INT, CollectorCostsPayload::dense, CollectorCostsPayload::new);

    public static CollectorCostsPayload current() {
        return new CollectorCostsPayload(InfinitusCollectorTier.DEFAULT.costPerCrystal(),
                InfinitusCollectorTier.COMPACT.costPerCrystal(), InfinitusCollectorTier.DENSE.costPerCrystal());
    }

    @Override
    public Type<CollectorCostsPayload> type() {
        return TYPE;
    }


    @SubscribeEvent
    public static void onReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != ATServerConfigs.SPEC) return;
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        server.execute(() -> {
            if (server == ServerLifecycleHooks.getCurrentServer() && server.isRunning()) {
                PacketDistributor.sendToAllPlayers(current());
            }
        });
    }
}
