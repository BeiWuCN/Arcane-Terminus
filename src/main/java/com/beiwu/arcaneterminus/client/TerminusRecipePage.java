package com.beiwu.arcaneterminus.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.client.render.GuiBlend;
import com.leclowndu93150.thaumaturge.client.render.research.RecipeDisplayWidget.ItemHit;
import com.leclowndu93150.thaumaturge.client.screen.TTScreenTextures;
import committee.nova.mods.avaritia.api.common.crafting.ICompressorRecipe;
import committee.nova.mods.avaritia.common.crafting.recipe.ExtremeSmithingRecipe;
import committee.nova.mods.avaritia.common.crafting.recipe.ShapedTableCraftingRecipe;
import committee.nova.mods.avaritia.init.registry.ModBlocks;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.Nullable;

public enum TerminusRecipePage {
    CRAFTING("block.avaritia.extreme_crafting_table", 17),
    SMITHING("block.avaritia.extreme_smithing_table", 7),
    COMPRESSION("block.avaritia.neutron_compressor", -4);

    private static final ResourceLocation SINGULARITY_INK = ArcaneTerminus.identifier("textures/gui/compressor_ink.png");
    private static final int MACHINE_Y = 73;
    private static final int GRID_PITCH = 17;
    private static final int SMITHING_PITCH = 28;
    private static final int[] GRID_EDGES = {-78, -51, -17, 17, 51, 78};
    private static final int[] SOURCE_OFFSETS = {0, 20, 20, 20, 52};
    private static final int[] SOURCE_LENGTHS = {52, 64, 64, 64, 50};
    private final Component title;
    private final int offsetY;

    TerminusRecipePage(String type, int offsetY) {
        title = Component.translatable(type);
        this.offsetY = offsetY;
    }

    public static @Nullable TerminusRecipePage forRecipe(RecipeHolder<?> holder) {
        if (!holder.id().getNamespace().equals(ArcaneTerminus.MODID)) return null;
        if (holder.value() instanceof ShapedTableCraftingRecipe shaped && shaped.getTier() == 4) return CRAFTING;
        if (holder.value() instanceof ExtremeSmithingRecipe) return SMITHING;
        if (holder.value() instanceof ICompressorRecipe) return COMPRESSION;
        return null;
    }

    public void render(GuiGraphics graphics, Recipe<?> recipe, int cx, int cy) {
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, title, cx - font.width(title) / 2, cy - 104, 0xFF504E50, false);
        if (this == CRAFTING) drawGrid(graphics, cx, cy + offsetY);
        else if (this == SMITHING) drawSmithing(graphics, cx, cy + offsetY);
        else if (recipe instanceof ICompressorRecipe compressor) {
            GuiBlend.blitTinted(graphics, SINGULARITY_INK, cx - 68, cy + offsetY - 40,
                    0, 0, 136, 80, 136, 80, 0xFFFFFFFF);
            String amount = "×" + compressor.getInputCount();
            graphics.drawString(font, amount, cx - font.width(amount) / 2, cy + offsetY + 35, 0xFF504138, false);
        }
        visit(recipe, cx, cy, (stack, x, y) -> {
            graphics.renderItem(stack, x, y);
            graphics.renderItemDecorations(font, stack, x, y);
            return null;
        });
    }

    private static void drawGrid(GuiGraphics graphics, int cx, int cy) {
        // Repeat the middle two cells of the book's sketch, keeping the fading outer strokes.
        for (int row = 0; row < SOURCE_OFFSETS.length; row++) {
            for (int column = 0; column < SOURCE_OFFSETS.length; column++) {
                int x = GRID_EDGES[column];
                int y = GRID_EDGES[row];
                sketch(graphics, cx + x, cy + y, GRID_EDGES[column + 1] - x, GRID_EDGES[row + 1] - y,
                        120 + SOURCE_OFFSETS[column], 30 + SOURCE_OFFSETS[row],
                        SOURCE_LENGTHS[column], SOURCE_LENGTHS[row]);
            }
        }
    }

    private static void drawSmithing(GuiGraphics graphics, int cx, int cy) {
        sketch(graphics, cx - 36, cy - 62, 72, 25, 137, 240, 78, 36);
        sketch(graphics, cx - 68, cy + 40, 136, 56, 108, 291, 136, 56);
        for (int sign = -1; sign <= 1; sign += 2) {
            int offset = sign * SMITHING_PITCH / 2;
            sketch(graphics, cx + offset - 5, cy - 5, 10, 10, 155, 281, 10, 10);
            sketch(graphics, cx - 5, cy + offset - 5, 10, 10, 155, 281, 10, 10);
        }
    }

    private static void sketch(GuiGraphics graphics, int x, int y, int width, int height,
                               int u, int v, int sourceWidth, int sourceHeight) {
        GuiBlend.blitTinted(graphics, TTScreenTextures.RESEARCH_BOOK_OVERLAY, x, y, width, height,
                u, v, sourceWidth, sourceHeight, 512, 512, 0xFFFFFFFF);
    }

    public @Nullable ItemHit hover(Recipe<?> recipe, int cx, int cy, double mouseX, double mouseY) {
        return visit(recipe, cx, cy, (stack, x, y) ->
                mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16
                        ? new ItemHit(stack, x, y) : null);
    }

    private @Nullable ItemHit visit(Recipe<?> recipe, int cx, int cy, SlotVisitor visitor) {
        int left = cx - 8;
        int top = cy + offsetY - 8;
        long cycle = Util.getMillis() / 1000;
        if (recipe instanceof ICompressorRecipe compressor) {
            var result = compressor.getResultItem(Minecraft.getInstance().level.registryAccess());
            var hit = visitor.accept(result, left, cy - 84);
            if (hit != null) return hit;
            hit = visitor.accept(display(compressor.getInput(), cycle), left, top);
            if (hit != null) return hit;
            return visitor.accept(ModBlocks.neutron_compressor.toStack(), left, cy + MACHINE_Y - 8);
        } else if (recipe instanceof ShapedTableCraftingRecipe shaped) {
            var hit = visitor.accept(shaped.result, left, cy - 84);
            if (hit != null) return hit;
            var ingredients = shaped.getIngredients();
            int width = shaped.getWidth();
            int startX = left - width / 2 * GRID_PITCH;
            int startY = top - shaped.getHeight() / 2 * GRID_PITCH;
            for (int i = 0; i < ingredients.size(); i++) {
                ItemStack stack = display(ingredients.get(i), cycle);
                if (stack.isEmpty()) continue;
                hit = visitor.accept(stack, startX + i % width * GRID_PITCH, startY + i / width * GRID_PITCH);
                if (hit != null) return hit;
            }
        } else if (recipe instanceof ExtremeSmithingRecipe smithing) {
            var hit = visitor.accept(smithing.result, left, cy - 84);
            if (hit != null) return hit;
            hit = visitor.accept(display(smithing.template, cycle), left - SMITHING_PITCH, top);
            if (hit != null) return hit;
            hit = visitor.accept(display(smithing.base, cycle), left, top);
            if (hit != null) return hit;
            // Re:Avaritia lists the three additions above, right of and below the base.
            ItemStack[] additions = smithing.additions.getItems();
            for (int i = 0; i < Math.min(3, additions.length); i++) {
                hit = visitor.accept(additions[i], left + (i == 1 ? SMITHING_PITCH : 0), top + (i - 1) * SMITHING_PITCH);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static ItemStack display(Ingredient ingredient, long cycle) {
        ItemStack[] choices = ingredient.getItems();
        return choices.length == 0 ? ItemStack.EMPTY : choices[(int) (cycle % choices.length)];
    }

    private interface SlotVisitor {
        @Nullable ItemHit accept(ItemStack stack, int x, int y);
    }
}
