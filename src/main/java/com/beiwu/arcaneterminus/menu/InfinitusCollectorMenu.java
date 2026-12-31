package com.beiwu.arcaneterminus.menu;

import com.beiwu.arcaneterminus.block.InfinitusCollectorBlockEntity;
import com.beiwu.arcaneterminus.registry.ATMenus;
import committee.nova.mods.avaritia.api.common.menu.BaseTileMenu;
import committee.nova.mods.avaritia.api.common.slot.OutputSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class InfinitusCollectorMenu extends BaseTileMenu<InfinitusCollectorBlockEntity> {
    private final ContainerData data;
    private final InfinitusCollectorBlockEntity collector;

    public InfinitusCollectorMenu(int id, Inventory playerInventory, FriendlyByteBuf buffer) {
        this(id, playerInventory, buffer.readBlockPos(), new SimpleContainerData(2));
    }

    public InfinitusCollectorMenu(int id, Inventory playerInventory, BlockPos pos, ContainerData data) {
        super(ATMenus.INFINITUS_COLLECTOR.get(), id, playerInventory, pos);
        this.data = data;
        collector = getTileEntity();
        this.addSlot(new OutputSlot(collector.getInventory(), 0, 80, 32));
        this.addDataSlots(data);
        this.createInventorySlots(playerInventory);
    }

    @Override
    public boolean stillValid(Player player) {
        return collector.stillValid(player);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int hotbar = slots.size() - 9;
        if (index == 0) {
            if (!moveItemStackTo(stack, 1, slots.size(), true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, original);
        } else if (index < hotbar) {
            if (!moveItemStackTo(stack, hotbar, slots.size(), false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 1, hotbar, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }

    public int duration() {
        return collector.getProductionTicks();
    }

    public int getProgress() {
        return (this.data.get(0) & 0xFFFF) | (this.data.get(1) << 16);
    }
}
