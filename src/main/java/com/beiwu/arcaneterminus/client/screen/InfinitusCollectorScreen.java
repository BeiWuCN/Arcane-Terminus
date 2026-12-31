package com.beiwu.arcaneterminus.client.screen;

import com.beiwu.arcaneterminus.block.infinituscollector.InfinitusCollectorTier;
import com.beiwu.arcaneterminus.menu.InfinitusCollectorMenu;
import committee.nova.mods.avaritia.Res;
import committee.nova.mods.avaritia.api.client.screen.BaseContainerScreen;
import committee.nova.mods.avaritia.client.screen.side.SideConfigButton;
import committee.nova.mods.avaritia.init.registry.ModTooltips;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class InfinitusCollectorScreen extends BaseContainerScreen<InfinitusCollectorMenu> {
    public InfinitusCollectorScreen(InfinitusCollectorMenu container, Inventory inventory, Component title) {
        super(container, inventory, title, Res.NEUTRON_COLLECTOR_TEX);
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new SideConfigButton(this, leftPos - 20, topPos));
    }

    @Override
    protected void renderFg(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int progress = menu.getProgress();
        if (progress <= 0 || mouseX <= leftPos + 99 || mouseX >= leftPos + 104
                || mouseY <= topPos + 30 || mouseY >= topPos + 50) return;
        String percent = InfinitusCollectorTier.formatProgress(progress, menu.duration());
        graphics.renderTooltip(font, ModTooltips.PROGRESS.args(percent).build(), mouseX, mouseY);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 88 - font.width(title) / 2, 6, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, 8, 72, 0x404040, false);
    }

    @Override
    protected void renderBgs(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int duration = menu.duration();
        if (duration <= 0 || menu.getProgress() <= 0) return;
        int height = (int) (Math.min(menu.getProgress(), duration) * 18L / duration);
        graphics.blit(Res.NEUTRON_COLLECTOR_TEX, leftPos + 99, topPos + 49 - height,
                176, 18 - height, 4, height, 256, 256);
    }
}
