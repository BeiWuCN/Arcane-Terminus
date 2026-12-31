package com.beiwu.arcaneterminus.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.compat.gauntlet.GauntletTier;
import com.beiwu.arcaneterminus.item.InfinityWands;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTGolemParts;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import committee.nova.mods.avaritia.init.registry.ModRarities;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public enum WorkshopItemStyle {
    BLAZE(ChatFormatting.YELLOW, 0),
    CRYSTAL(ChatFormatting.AQUA, 0.42F),
    NEUTRON(ChatFormatting.LIGHT_PURPLE, 0.50F),
    REFINED(ChatFormatting.LIGHT_PURPLE, 0.60F),
    LEGEND(ChatFormatting.GOLD, 0.74F),
    COSMIC(ChatFormatting.RED, 0.92F);

    private static final ResourceLocation MIST = ResourceLocation.fromNamespaceAndPath("avaritia", "misc/halo");
    private static final ResourceLocation NOISE = ResourceLocation.fromNamespaceAndPath("avaritia", "misc/halo_noise");
    final ChatFormatting color;
    private final float opacity;

    WorkshopItemStyle(ChatFormatting color, float opacity) {
        this.color = color;
        this.opacity = opacity;
    }

    static WorkshopItemStyle equipment(ItemStack stack) {
        if (stack.is(TTItems.GOLEM_PLACER.get())) {
            var parts = stack.get(TTDataComponents.GOLEM_PROPERTIES);
            if (parts == null) return null;
            var id = TTGolemParts.materials().getKey(parts.material());
            if (id == null || !ArcaneTerminus.MODID.equals(id.getNamespace())) return null;
            return switch (id.getPath()) {
                case "blaze_cube" -> BLAZE;
                case "crystal_matrix" -> CRYSTAL;
                case "neutron" -> NEUTRON;
                case "infinity" -> COSMIC;
                default -> null;
            };
        }
        var tier = GauntletTier.of(stack);
        if (tier != null) return switch (tier) {
            case CRYSTAL_MATRIX -> CRYSTAL;
            case NEUTRONIUM -> NEUTRON;
            case INFINITY -> COSMIC;
        };
        if (InfinityWands.isInfinityNeutronium(stack)) return COSMIC;
        return InfinityWands.isCrystalMatrixNeutronium(stack) ? NEUTRON : null;
    }

    private static WorkshopItemStyle background(ItemStack stack) {
        if (stack.is(ATItems.CAUSALITY_COLLAPSER_PEARL.get())) return COSMIC;
        if (!(stack.getItem() instanceof BlockItem)) return equipment(stack);
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!ArcaneTerminus.MODID.equals(id.getNamespace())) return null;
        return material(id, stack.getRarity());
    }

    public static WorkshopItemStyle material(ResourceLocation id, Rarity rarity) {
        if (id.getPath().contains("neutron")) return NEUTRON;
        if (rarity == Rarity.COMMON || rarity == Rarity.UNCOMMON) return null;
        if (rarity == Rarity.RARE) return CRYSTAL;
        if (rarity == Rarity.EPIC) return REFINED;
        return rarity == ModRarities.LEGEND.getValue() ? LEGEND : COSMIC;
    }

    public int haloColor() {
        return Math.round(opacity * 255) << 24 | (this == NEUTRON ? 0xFFFFFF : 0);
    }

    public static void draw(GuiGraphics graphics, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        var style = background(stack);
        if (style == null || style.opacity == 0) return;
        var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(style == NEUTRON ? NOISE : MIST);
        float tint = style == NEUTRON ? 1 : 0;
        graphics.blit(x - 3, y - 3, 0, 22, 22, sprite, tint, tint, tint, style.opacity);
    }
}
