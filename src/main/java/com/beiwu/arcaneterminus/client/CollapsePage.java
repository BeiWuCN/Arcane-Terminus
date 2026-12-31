package com.beiwu.arcaneterminus.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.FurnaceMaterials;
import com.beiwu.arcaneterminus.block.NineRealmsBatch;
import com.beiwu.arcaneterminus.client.render.blackhole.PrismBlackHoleRenderer;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.leclowndu93150.thaumaturge.client.render.GuiBlend;
import com.leclowndu93150.thaumaturge.client.render.research.RecipeDisplayWidget.ItemHit;
import com.leclowndu93150.thaumaturge.client.screen.TTScreenTextures;
import committee.nova.mods.avaritia.core.singularity.Singularity;
import committee.nova.mods.avaritia.core.singularity.SingularityReloadListener;
import committee.nova.mods.avaritia.init.registry.ModItems;
import committee.nova.mods.avaritia.util.SingularityUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;

import java.util.List;

public enum CollapsePage {
    MATTER("matter", NineRealmsBatch.MATTER_COST, ModItems.neutron_ingot.get()),
    CRYSTAL("crystal", NineRealmsBatch.CRYSTAL_COST, ModItems.infinity_catalyst.get()),
    BLOCK("block", NineRealmsBatch.BLOCK_COST, ModItems.singularity.get()),
    SINGULARITY("singularity", NineRealmsBatch.SINGULARITY_COST, ModItems.eternal_singularity.get());

    private static final ResourceLocation FURNACE = ArcaneTerminus.identifier("textures/gui/collapse.png");
    public static final int INPUT_X = 22, INPUT_Y = 7, OUTPUT_X = 96, OUTPUT_Y = 55;
    private final int cost;
    private final ItemLike product;
    private final ResourceLocation id;
    private final List<RecipeHolder<?>> bookmark;

    CollapsePage(String key, int cost, ItemLike product) {
        this.cost = cost;
        this.product = product;
        id = ArcaneTerminus.identifier("collapse/" + key);
        bookmark = List.of(new RecipeHolder<>(id, new ShapelessRecipe("", CraftingBookCategory.MISC,
                new ItemStack(product), NonNullList.create())));
    }

    public static @Nullable CollapsePage find(ResourceLocation id) {
        if (!id.getNamespace().equals(ArcaneTerminus.MODID) || !id.getPath().startsWith("collapse/")) return null;
        for (var page : values()) if (page.id.equals(id)) return page;
        return null;
    }

    public List<RecipeHolder<?>> bookmark() {
        if (this == BLOCK) {
            var output = result();
            if (output.isEmpty()) return List.of();
            return List.of(new RecipeHolder<>(id, new ShapelessRecipe("", CraftingBookCategory.MISC,
                    output, NonNullList.create())));
        }
        return bookmark;
    }

    public ItemStack result() {
        if (this == BLOCK) {
            var pair = blockExample();
            return pair == null ? ItemStack.EMPTY : NineRealmsBatch.singularity(pair.singularity());
        }
        return new ItemStack(product);
    }

    public List<ItemStack> inputs() {
        return switch (this) {
            case MATTER -> List.of(new ItemStack(Items.COBBLESTONE), new ItemStack(Items.DIRT), new ItemStack(Items.STICK));
            case BLOCK -> {
                var pair = blockExample();
                yield pair == null ? List.of() : List.of(pair.block().getDefaultInstance());
            }
            case CRYSTAL -> List.of(ATItems.INFINITUS_CRYSTAL.toStack());
            case SINGULARITY -> {
                var inputs = singularities().stream().map(SingularityUtils::getItemForSingularity).toList();
                yield inputs.isEmpty() ? List.of(new ItemStack(ModItems.singularity.get()))
                        : inputs;
            }
        };
    }

    private static List<Singularity> singularities() {
        return SingularityReloadListener.INSTANCE.getAllSingularities().values().stream()
                .filter(type -> !NineRealmsBatch.isEternalSingularity(type.getRegistryName())).toList();
    }

    private static FurnaceMaterials.@Nullable BlockExample blockExample() {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        var pairs = FurnaceMaterials.blockExamples(level);
        return pairs.isEmpty() ? null : pairs.get(Math.floorMod(level.getGameTime() / 40, pairs.size()));
    }

    private ItemStack example() {
        long step = Minecraft.getInstance().level.getGameTime() / 32;
        if (this == SINGULARITY) {
            var types = singularities();
            return types.isEmpty() ? new ItemStack(ModItems.singularity.get())
                    : SingularityUtils.getItemForSingularity(types.get(Math.floorMod(step, types.size())));
        }
        var stacks = inputs();
        return stacks.isEmpty() ? ItemStack.EMPTY : stacks.get(Math.floorMod(step, stacks.size()));
    }

    public void draw(GuiGraphics g, int x, int y) {
        var client = Minecraft.getInstance();
        GuiBlend.withAlphaBlend(g, () -> {
            g.blit(TTScreenTextures.RESEARCH_BOOK_OVERLAY, x + 89, y + 48, 41, 7, 30, 30, 512, 512);
            g.blit(TTScreenTextures.RESEARCH_BOOK_OVERLAY, x + 40, y + 7, 199, 168, 26, 26, 512, 512);
            g.blit(FURNACE, x + 25, y + 34, 0, 0, 58, 58, 64, 64);
        });
        g.flush();
        var pose = g.pose();
        pose.pushPose();
        try {
            pose.translate(x + 54, y + 63, 100);
            pose.scale(28, -28, 28);
            pose.mulPose(Axis.ZP.rotationDegrees(-12));
            pose.mulPose(Axis.XP.rotationDegrees(22));
            float angle = (client.level.getGameTime() % 360 + client.getTimer().getGameTimeDeltaPartialTick(false));
            pose.mulPose(Axis.YP.rotationDegrees(angle));
            PrismBlackHoleRenderer.COLLAPSED_STAR.render(pose.last(), client.renderBuffers().bufferSource(),
                    0.70F * 7 / 32, 0.70F, 0.70F * PrismBlackHoleRenderer.PRISM_DISK_HALF_HEIGHT, OverlayTexture.NO_OVERLAY);
            g.flush();
        } finally {
            pose.popPose();
        }
        String count = "×" + cost;
        g.drawString(client.font, count, x + 30 - client.font.width(count) / 2, y + 24, 0xFF504030, false);
    }

    public void renderBook(GuiGraphics g, int cx, int cy) {
        int x = cx - 72, y = cy - 54;
        var title = Component.translatable("gui.arcane_terminus.collapse");
        var font = Minecraft.getInstance().font;
        g.drawString(font, title, cx - font.width(title) / 2, cy - 99, 0xFF504030, false);
        g.renderItem(ATItems.NINE_REALMS_FURNACE.toStack(), cx - 8, cy - 84);
        draw(g, x, y);
        g.renderItem(example(), x + INPUT_X, y + INPUT_Y);
        g.renderItem(result(), x + OUTPUT_X, y + OUTPUT_Y);
    }

    public @Nullable ItemHit hover(int cx, int cy, double mx, double my) {
        int x = cx - 72, y = cy - 54;
        if (Math.abs(mx - cx) < 8 && Math.abs(my - cy + 76) < 8)
            return new ItemHit(ATItems.NINE_REALMS_FURNACE.toStack(), cx - 8, cy - 84);
        if (Math.abs(mx - x - INPUT_X - 8) < 8 && Math.abs(my - y - INPUT_Y - 8) < 8)
            return new ItemHit(example(), x + INPUT_X, y + INPUT_Y);
        if (Math.abs(mx - x - OUTPUT_X - 8) < 8 && Math.abs(my - y - OUTPUT_Y - 8) < 8)
            return new ItemHit(result(), x + OUTPUT_X, y + OUTPUT_Y);
        return null;
    }
}
