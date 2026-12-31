package com.beiwu.arcaneterminus.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.config.ATClientConfigs;
import com.beiwu.arcaneterminus.network.WhiteHoleSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class WhiteHolePreferences {
    private static ClientPacketListener connection;
    private static WhiteHoleSettings sent;

    @SubscribeEvent
    public static void sync(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if (connection != client.getConnection()) {
            connection = client.getConnection();
            sent = null;
        }
        if (connection == null || client.player == null || !connection.getConnection().isConnected()) return;
        float scale = (float) ATClientConfigs.WHITE_HOLE_SCALE.getAsDouble();
        int clearance = ATClientConfigs.WHITE_HOLE_CLEARANCE.getAsInt();
        if (sent != null && sent.scale() == scale && sent.clearance() == clearance) return;
        sent = new WhiteHoleSettings(scale, clearance);
        PacketDistributor.sendToServer(sent);
    }
}
