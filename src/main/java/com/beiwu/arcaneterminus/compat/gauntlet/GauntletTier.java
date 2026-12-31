package com.beiwu.arcaneterminus.compat.gauntlet;

import com.beiwu.arcaneterminus.registry.ATDataComponents;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.beiwu.arcaneterminus.registry.ATWandParts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

public enum GauntletTier implements StringRepresentable {
    CRYSTAL_MATRIX("crystal_matrix", 8, 16.0F, 16, 4_000),
    NEUTRONIUM("neutronium", 32, 64.0F, 64, 16_000),
    INFINITY("infinity", 1, 256.0F, 0, 2_560_000);

    public static final String MOD = "casters_gauntlet";
    public static final ResourceLocation TAB = ResourceLocation.fromNamespaceAndPath(MOD, MOD);
    public static final ResourceLocation BASE = ResourceLocation.fromNamespaceAndPath(MOD, "casters_gauntlet_basic");

    private final String id;
    private final int speed;
    private final float power;
    private final int costDivisor;
    private final int capacity;

    GauntletTier(String id, int speed, float power, int costDivisor, int capacity) {
        this.id = id;
        this.speed = speed;
        this.power = power;
        this.costDivisor = costDivisor;
        this.capacity = capacity;
    }

    public int capacity() {
        return capacity;
    }

    public float costModifier() {
        return costDivisor == 0 ? 0 : 1.0F / costDivisor;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public String nameKey() {
        return "item.arcane_terminus." + id + "_gauntlet";
    }

    public static @Nullable GauntletTier of(ItemStack stack) {
        var tier = stack.get(ATDataComponents.GAUNTLET_TIER.get());
        return tier != null && BASE.equals(BuiltInRegistries.ITEM.getKey(stack.getItem())) ? tier : null;
    }

    public int interval(int ticks) {
        if (ticks <= 0) return ticks;
        return this == INFINITY ? 1 : Math.ceilDiv(ticks, speed);
    }

    public int charge(int elapsed) {
        if (elapsed <= 0) return elapsed;
        return this == INFINITY ? Integer.MAX_VALUE : (int) Math.min((long) elapsed * speed, Integer.MAX_VALUE);
    }

    public int visCost(int centivis) {
        return costDivisor == 0 ? 0 : Math.ceilDiv(centivis, costDivisor);
    }

    public float power() {
        return power;
    }

    public com.leclowndu93150.thaumaturge.content.wands.WandParts parts() {
        var cap = this == INFINITY ? ATWandParts.INFINITY.get() : ATWandParts.CRYSTAL_MATRIX.get();
        var rod = this == CRYSTAL_MATRIX
                ? com.leclowndu93150.thaumaturge.registry.TTWandParts.rods().get(ResourceLocation.fromNamespaceAndPath(MOD, "silverwood"))
                : ATWandParts.NEUTRONIUM.get();
        return new com.leclowndu93150.thaumaturge.content.wands.WandParts(cap, rod, false);
    }

    public static void addToTab(CreativeModeTab.Output output) {
        if (!ModList.get().isLoaded(MOD)) return;
        output.accept(ATItems.FOCUS_SETTING_CRYSTAL_MATRIX.get());
        output.accept(ATItems.FINGER_CAPS_CRYSTAL_MATRIX.get());
        output.accept(ATItems.MAGIC_CIRCUIT_INLAY_CRYSTAL_MATRIX.get());
        output.accept(ATItems.FOCUS_SETTING_NEUTRONIUM.get());
        output.accept(ATItems.FINGER_CAPS_NEUTRONIUM.get());
        output.accept(ATItems.MAGIC_CIRCUIT_INLAY_NEUTRONIUM.get());
        output.accept(ATItems.FOCUS_SETTING_INFINITY.get());
        output.accept(ATItems.FINGER_CAPS_INFINITY.get());
        output.accept(ATItems.MAGIC_CIRCUIT_INLAY_INFINITY.get());
        BuiltInRegistries.ITEM.getOptional(BASE).ifPresent(item -> {
            for (var tier : values()) {
                var stack = item.getDefaultInstance();
                stack.set(ATDataComponents.GAUNTLET_TIER, tier);
                stack.set(com.leclowndu93150.thaumaturge.registry.TTDataComponents.WAND_PARTS, tier.parts());
                stack.set(DataComponents.ITEM_NAME, Component.translatable(tier.nameKey()).withStyle(switch (tier) {
                    case CRYSTAL_MATRIX -> ChatFormatting.AQUA;
                    case NEUTRONIUM -> ChatFormatting.LIGHT_PURPLE;
                    case INFINITY -> ChatFormatting.RED;
                }));
                output.accept(stack);
            }
        });
    }
}
