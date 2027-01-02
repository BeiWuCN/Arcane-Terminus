package com.beiwu.arcaneterminus.network;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.client.CollectorPage;
import com.beiwu.arcaneterminus.client.render.AegisAnimation;
import com.beiwu.arcaneterminus.client.render.CollectorNodeFlow;
import com.beiwu.arcaneterminus.client.render.MatrixEssentiaFlow;
import com.beiwu.arcaneterminus.client.render.UrnVisFlow;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.network.ClientboundAuraSnapshotPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class ATNetwork {
    private ATNetwork() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        // Keep client class resolution inside the receiving callbacks on dedicated servers.
        var registrar = event.registrar("1");
        registrar.playToServer(WhiteHoleSettings.TYPE, WhiteHoleSettings.CODEC,
                (data, context) -> data.apply((ServerPlayer) context.player()));
        registrar.playToServer(WhiteHoleSightPayload.TYPE, WhiteHoleSightPayload.CODEC,
                (data, context) -> data.check((ServerPlayer) context.player()));
        registrar.playToClient(BlastCompletePayload.TYPE, BlastCompletePayload.CODEC, (data, context) -> {
            if (context.player().level().dimension().location().equals(data.dimension())) {
                net.minecraft.client.Minecraft.getInstance().levelRenderer.needsUpdate();
            }
        });
        registrar.playToClient(AegisRefillPayload.TYPE, AegisRefillPayload.CODEC,
                (data, context) -> AegisAnimation.start(context.player(), data));
        registrar.playToClient(CollectorCostsPayload.TYPE, CollectorCostsPayload.CODEC,
                (data, context) -> CollectorPage.updateCosts(data));
        registrar.playToClient(CollectorFlowPayload.TYPE, CollectorFlowPayload.CODEC,
                (data, context) -> CollectorNodeFlow.refresh(data.node(), data.collector()));
        registrar.playToClient(MatrixFlowPayload.TYPE, MatrixFlowPayload.CODEC,
                (data, context) -> MatrixEssentiaFlow.spawn(data));
        event.registrar("2").playToClient(UrnReleasePayload.TYPE, UrnReleasePayload.CODEC,
                (data, context) -> UrnVisFlow.start(data.urn(), data.directions(), data.wispCount()));
    }

    public static void syncAura(ServerLevel server, BlockPos pos) {
        ChunkPos chunk = new ChunkPos(pos);
        PacketDistributor.sendToPlayersTrackingChunk(server, chunk, new ClientboundAuraSnapshotPayload(
                chunk.x, chunk.z, (short) AuraHelper.getAuraBase(server, pos),
                AuraHelper.getVis(server, pos), AuraHelper.getFlux(server, pos)));
    }
}
