package com.beiwu.arcaneterminus.client.render;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.item.AegisGirdleItem;
import com.beiwu.arcaneterminus.network.AegisRefillPayload;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.GlStateBackup;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class AegisAnimation {
    private static final ResourceLocation REFILL = ArcaneTerminus.identifier("textures/gui/aegis_refill.png");
    private static final int FRAMES = 16;
    private static final GlStateBackup RENDER_STATE = new GlStateBackup();
    private static Playback active;

    private record Playback(Player player, Level level, ItemStack stack, long serverTick, int startTick) {
        int frame() {
            return player.tickCount - startTick;
        }

        boolean current() {
            Minecraft client = Minecraft.getInstance();
            return client.player == player && client.level == level && player.isAlive()
                    && frame() >= 0 && frame() < FRAMES;
        }
    }

    private AegisAnimation() {}

    public static void start(Player player, AegisRefillPayload payload) {
        Minecraft client = Minecraft.getInstance();
        if (player != client.player || player.level() != client.level || !player.isAlive()
                || !player.level().dimension().location().equals(payload.dimension())) return;
        if (active != null && active.current() && payload.gameTime() <= active.serverTick()) return;

        ItemStack stack = AegisGirdleItem.equippedStack(player);
        if (!stack.isEmpty()) {
            active = new Playback(player, player.level(), stack, payload.gameTime(), player.tickCount);
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (active != null && (!active.current() || AegisGirdleItem.equippedStack(active.player()) != active.stack())) {
            active = null;
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        active = null;
    }

    public static void renderSlot(GuiGraphics graphics, ItemStack stack, int x, int y) {
        if (active != null && active.stack() == stack && active.current()) {
            int frame = active.frame();
            // Keep the atlas ticking underneath and fade back to its live phase.
            float opacity = Math.min(1F, Math.min(frame / 2F, (FRAMES - 1 - frame) / 4F));
            draw(graphics, x, y, 180, frame, opacity);
        }
    }

    public static void renderHud(GuiGraphics graphics) {
        if (active == null || !active.current()) return;
        Minecraft client = Minecraft.getInstance();
        if (client.options.hideGui || client.screen != null || client.getCameraEntity() != client.player) return;

        int frame = active.frame();
        int x = graphics.guiWidth() / 2 + 122;
        int y = graphics.guiHeight() - 20;
        draw(graphics, x, y, 0, frame, Math.min(1F, (FRAMES - frame) / 4F));
    }

    private static void draw(GuiGraphics graphics, int x, int y, int z, int frame, float opacity) {
        if (opacity <= 0) return;
        float[] color = RenderSystem.getShaderColor().clone();
        RenderSystem.backupGlState(RENDER_STATE);
        try {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            graphics.setColor(1, 1, 1, opacity);
            graphics.blit(REFILL, x, y, z, 0F, frame * 16F, 16, 16, 16, FRAMES * 16);
        } finally {
            graphics.setColor(color[0], color[1], color[2], color[3]);
            RenderSystem.restoreGlState(RENDER_STATE);
        }
    }
}
