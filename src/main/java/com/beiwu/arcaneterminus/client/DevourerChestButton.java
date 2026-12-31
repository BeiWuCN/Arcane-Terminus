package com.beiwu.arcaneterminus.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.DevourerChestBlockEntity;
import committee.nova.mods.avaritia.client.screen.InfinityChestScreen;
import committee.nova.mods.avaritia.common.menu.InfinityChestMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class DevourerChestButton extends AbstractButton {
    private static final ResourceLocation TEXTURE = ArcaneTerminus.identifier("textures/gui/devourer_controls.png");
    private final InfinityChestMenu menu;
    private final DevourerChestBlockEntity chest;
    private final int action;
    private int displayed = -1;

    @SubscribeEvent
    public static void init(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof InfinityChestScreen screen)) return;
        var menu = screen.getMenu();
        if (!(menu.player.level().getBlockEntity(menu.blockPos) instanceof DevourerChestBlockEntity chest)) return;
        int x = screen.getGuiLeft() + 267;
        int y = screen.getGuiTop() + 187;
        event.addListener(new DevourerChestButton(x, y, menu, chest, DevourerChestBlockEntity.TOGGLE));
        event.addListener(new DevourerChestButton(x + 18, y, menu, chest, DevourerChestBlockEntity.CYCLE_RADIUS));
    }

    private DevourerChestButton(int x, int y, InfinityChestMenu menu, DevourerChestBlockEntity chest, int action) {
        super(x, y, 17, 17, Component.empty());
        this.menu = menu;
        this.chest = chest;
        this.action = action;
    }

    @Override
    public void onPress() {
        var mc = Minecraft.getInstance();
        if (mc.gameMode != null && mc.player != null && mc.player.containerMenu == menu && !chest.isRemoved()) {
            mc.gameMode.handleInventoryButtonClick(menu.containerId, action);
        }
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean toggle = action == DevourerChestBlockEntity.TOGGLE;
        int state = toggle ? (chest.enabled() ? 1 : 0) : chest.radius() * 2 + 1;
        if (state != displayed) {
            displayed = state;
            setMessage(toggle ? Component.translatable(chest.enabled()
                    ? "gui.arcane_terminus.devourer_chest.on" : "gui.arcane_terminus.devourer_chest.off")
                    : Component.translatable("gui.arcane_terminus.devourer_chest.range", state, state, state));
            setTooltip(Tooltip.create(getMessage()));
        }
        active = !chest.isRemoved() && menu.canPlayerModify(menu.player);
        int u = toggle ? state * 17 : 34;
        graphics.blit(TEXTURE, getX(), getY(), u, isHoveredOrFocused() && active ? 17 : 0, 17, 17, 51, 34);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
