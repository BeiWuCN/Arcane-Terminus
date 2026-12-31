package com.beiwu.arcaneterminus.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

public class InfinityScribingToolsItem extends Item {
    // Thaumaturge's research table expects a positive ink capacity.
    public static final int MAX_DAMAGE = 1000;

    public InfinityScribingToolsItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void setDamage(@NonNull ItemStack stack, int damage) {
        super.setDamage(stack, 0);
    }

    @Override
    public void inventoryTick(@NonNull ItemStack stack, @NonNull Level level, @NonNull Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (stack.getDamageValue() > 0) {
            stack.setDamageValue(0);
        }
    }
}
