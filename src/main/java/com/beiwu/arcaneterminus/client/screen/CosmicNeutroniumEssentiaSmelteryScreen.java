package com.beiwu.arcaneterminus.client.screen;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.CosmicNeutroniumEssentiaSmelteryBlockEntity;
import com.beiwu.arcaneterminus.menu.CosmicNeutroniumEssentiaSmelteryMenu;
import com.leclowndu93150.thaumaturge.client.screen.AbstractTTContainerScreen;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.SmelterGauge;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.NonNull;

public class CosmicNeutroniumEssentiaSmelteryScreen extends AbstractTTContainerScreen<CosmicNeutroniumEssentiaSmelteryMenu> {
    private static final ResourceLocation TEXTURE = ArcaneTerminus.identifier("textures/gui/cosmic_neutronium_essentia_smeltery.png");

    public CosmicNeutroniumEssentiaSmelteryScreen(CosmicNeutroniumEssentiaSmelteryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderLabels(@NonNull GuiGraphics graphics, int xm, int ym) {
        String title = this.getTitle().getString();
        graphics.drawString(this.font, title, 88 - this.font.width(title) / 2, 6, -12566464, false);
        graphics.drawString(this.font, this.playerInventoryTitle, 8, 72, -12566464, false);
    }

    @Override
    protected void renderBackgroundOverlay(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        if (menu.blockEntity() != null) {
            CosmicNeutroniumEssentiaSmelteryBlockEntity smeltery = menu.blockEntity();
            int visScaled = 0;
            if (smeltery != null) {
                visScaled = smeltery.scaled(SmelterGauge.ESSENTIA, 46);
            }
            if (visScaled > 0) {
                graphics.blit(

                        TEXTURE,
                        x + 62,
                        y + 67 - visScaled,
                        177,
                        47 - visScaled,
                        8,
                        visScaled,
                        256,
                        256);
            }
        }
    }
}
