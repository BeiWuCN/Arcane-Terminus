package com.beiwu.arcaneterminus.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.client.render.GuiBlend;
import com.leclowndu93150.thaumaturge.client.screen.TTScreenTextures;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class LimitInfusionBookPage {
    private static final ResourceLocation STARS = ArcaneTerminus.identifier("textures/gui/limit_infusion_book.png");
    private static final int WIDTH = 146;
    private static final int HEIGHT = 190;

    private LimitInfusionBookPage() {
    }

    public static void renderBackground(GuiGraphics graphics, int cx, int cy) {
        int x = cx - WIDTH / 2;
        int y = cy - 91;
        GuiBlend.withAlphaBlend(graphics, () -> {
            graphics.blit(STARS, x, y, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
            graphics.blit(TTScreenTextures.RESEARCH_BOOK_OVERLAY, x + 30, y + 40, 413, 154, 86, 86, 512, 512);
            graphics.blit(TTScreenTextures.RESEARCH_BOOK_OVERLAY, x + 57, y, 40, 6, 32, 32, 512, 512);
        });
    }
}
