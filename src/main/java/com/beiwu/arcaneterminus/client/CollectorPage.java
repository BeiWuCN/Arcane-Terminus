package com.beiwu.arcaneterminus.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.infinituscollector.InfinitusCollectorTier;
import com.beiwu.arcaneterminus.network.CollectorCostsPayload;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.client.render.GuiBlend;
import com.leclowndu93150.thaumaturge.client.render.research.RecipeDisplayWidget.ItemHit;
import com.leclowndu93150.thaumaturge.client.screen.TTScreenTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;

import java.util.List;

public enum CollectorPage {
    BASIC(InfinitusCollectorTier.DEFAULT, ATBlocks.INFINITUS_COLLECTOR),
    COMPACT(InfinitusCollectorTier.COMPACT, ATBlocks.INFINITUS_COLLECTOR_COMPACT),
    DENSE(InfinitusCollectorTier.DENSE, ATBlocks.INFINITUS_COLLECTOR_DENSE),
    ENDLESS(InfinitusCollectorTier.ENDLESS, ATBlocks.INFINITUS_COLLECTOR_ENDLESS);

    private static final int MACHINE_SIZE = 22;
    private static final int MACHINE_CENTER_Y = 6;
    private static final ResourceLocation INK = ArcaneTerminus.identifier("textures/gui/collector_ink.png");
    private static final ResourceLocation NODES = ResourceLocation.fromNamespaceAndPath("thaumaturge", "textures/misc/auranodes.png");
    private final InfinitusCollectorTier tier;
    private final ItemLike block;
    private final ResourceLocation id;
    private final List<RecipeHolder<?>> bookmark;

    CollectorPage(InfinitusCollectorTier tier, ItemLike block) {
        this.tier = tier;
        this.block = block;
        id = ArcaneTerminus.identifier("collection/" + tier.name);
        // Thaumaturge reads the bookmark icon from a RecipeHolder. This display never enters the recipe manager.
        bookmark = List.of(new RecipeHolder<>(id, new ShapelessRecipe("", CraftingBookCategory.MISC,
                tier.createProductionStack(), NonNullList.create())));
    }

    public List<RecipeHolder<?>> bookmark() {
        return bookmark;
    }

    public static @Nullable CollectorPage find(ResourceLocation id) {
        if (!id.getNamespace().equals(ArcaneTerminus.MODID) || !id.getPath().startsWith("collection/")) return null;
        for (CollectorPage page : values()) {
            if (page.id.equals(id)) return page;
        }
        return null;
    }

    public ItemStack collector() {
        return new ItemStack(block);
    }

    public ItemStack crystal() {
        return tier.createProductionStack();
    }

    private static @Nullable CollectorCostsPayload costs;

    public static void updateCosts(@Nullable CollectorCostsPayload payload) {
        costs = payload;
    }

    private Component cost() {
        return switch (this) {
            case BASIC -> Component.translatable("gui.arcane_terminus.vis_cost", costs == null ? tier.defaultCost() : costs.vis());
            case COMPACT -> Component.translatable("gui.arcane_terminus.node_cost", costs == null ? tier.defaultCost() : costs.compact());
            case DENSE -> Component.translatable("gui.arcane_terminus.node_cost", costs == null ? tier.defaultCost() : costs.dense());
            case ENDLESS -> Component.translatable("gui.arcane_terminus.node_imprint");
        };
    }

    public void renderBook(GuiGraphics g, int x, int y) {
        ItemStack machine = collector();
        centered(g, machine.getHoverName(), x, y - 100);
        g.renderItem(crystal(), x - 8, y - 84);
        ink(g, x - 6, y - 51, 12, 30, 129, 129, 36, 90);
        ink(g, x - 40, y - 9, 80, 42, 0, 0, 240, 126);
        g.pose().pushPose();
        g.pose().translate(x, y + MACHINE_CENTER_Y, 0);
        g.pose().scale(MACHINE_SIZE / 16F, MACHINE_SIZE / 16F, 1);
        g.renderItem(machine, -8, -8);
        g.pose().popPose();
        overlay(g, x - 49, y + 49, 98, 8, 228, 147, 98, 8);
        source(g, x, y + 73);
        centered(g, cost(), x, y + 89);
    }

    public @Nullable ItemHit hover(int x, int y, double mx, double my) {
        if (Math.abs(mx - x) < 8 && Math.abs(my - y + 76) < 8) return new ItemHit(crystal(), x - 8, y - 84);
        int centerY = y + MACHINE_CENTER_Y;
        if (Math.abs(mx - x) < MACHINE_SIZE / 2 && Math.abs(my - centerY) < MACHINE_SIZE / 2) {
            return new ItemHit(collector(), x - 8, centerY - 8);
        }
        return null;
    }

    public void renderJei(GuiGraphics g) {
        ink(g, 22, 27, 48, 25, 0, 0, 240, 126);
        ink(g, 71, 27, 30, 12, 21, 144, 90, 36);
        overlay(g, 107, 17, 32, 32, 40, 6, 32, 32);
        Component text = cost();
        var font = Minecraft.getInstance().font;
        int start = (164 - font.width(text) - 24) / 2;
        source(g, start + 9, 67);
        g.drawString(font, text, start + 24, 63, 0xFF504E50, false);
    }

    private void source(GuiGraphics g, int x, int y) {
        if (this == BASIC) {
            overlay(g, x - 8, y - 8, 16, 16, 135, 152, 23, 23);
            return;
        }
        nodeLayer(g, x, y, 36, 0, 0xFF452066);
        nodeLayer(g, x - 3, y + 1, 24, 0, 0x9E4DD7E4);
        nodeLayer(g, x + 3, y - 1, 22, 0, 0x8AE48AF0);
        nodeLayer(g, x, y, 22, 7, 0xFFFFFFFF);
    }

    private static void nodeLayer(GuiGraphics g, int x, int y, int size, int row, int color) {
        GuiBlend.blitTinted(g, NODES, x - size / 2, y - size / 2, size, size,
                384, row * 64, 64, 64, 2048, 2048, color);
    }

    private static void centered(GuiGraphics g, Component text, int x, int y) {
        var font = Minecraft.getInstance().font;
        g.drawString(font, text, x - font.width(text) / 2, y - 4, 0xFF504E50, false);
    }

    private static void ink(GuiGraphics g, int x, int y, int w, int h, int u, int v, int sw, int sh) {
        GuiBlend.blitTinted(g, INK, x, y, w, h, u, v, sw, sh, 256, 256, 0xFFFFFFFF);
    }

    private static void overlay(GuiGraphics g, int x, int y, int w, int h, int u, int v, int sw, int sh) {
        GuiBlend.blitTinted(g, TTScreenTextures.RESEARCH_BOOK_OVERLAY, x, y, w, h, u, v, sw, sh, 512, 512, 0xFFFFFFFF);
    }
}
