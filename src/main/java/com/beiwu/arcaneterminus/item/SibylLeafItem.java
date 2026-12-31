package com.beiwu.arcaneterminus.item;

import com.beiwu.arcaneterminus.registry.ATItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class SibylLeafItem extends Item {
    public SibylLeafItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return stack.copyWithCount(1);
    }

    public static boolean substitutesFor(Player player, Item ingredient) {
        return ingredient == Items.PAPER && player.getInventory().contains(stack -> stack.is(ATItems.SIBYL_LEAF));
    }
}
