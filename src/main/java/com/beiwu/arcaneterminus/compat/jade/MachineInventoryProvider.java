package com.beiwu.arcaneterminus.compat.jade;

import com.beiwu.arcaneterminus.block.CosmicNeutroniumEssentiaSmelteryBlockEntity;
import com.beiwu.arcaneterminus.block.DevourerChestBlockEntity;
import com.beiwu.arcaneterminus.block.HalahalaUrnBlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.Accessor;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.view.ClientViewGroup;
import snownee.jade.api.view.IClientExtensionProvider;
import snownee.jade.api.view.IServerExtensionProvider;
import snownee.jade.api.view.ItemView;
import snownee.jade.api.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

enum MachineInventoryProvider implements IServerExtensionProvider<ItemStack>, IClientExtensionProvider<ItemStack, ItemView> {
    INSTANCE;

    private static final int PREVIEW_LIMIT = 18;

    @Override
    public ResourceLocation getUid() {
        return JadeOption.MACHINE_INVENTORY.id;
    }

    @Override
    public int getDefaultPriority() {
        return -100;
    }

    @Override
    public List<ViewGroup<ItemStack>> getGroups(Accessor<?> accessor) {
        if (!(accessor instanceof BlockAccessor block)) return null;
        var machine = block.getBlockEntity();
        if (machine instanceof CosmicNeutroniumEssentiaSmelteryBlockEntity smelter) {
            var inventory = smelter.itemSlots();
            var contents = new ArrayList<ItemStack>();
            for (int i = 0; i < inventory.getSlots(); i++) {
                var stack = inventory.getStackInSlot(i);
                if (!stack.isEmpty()) contents.add(stack.copy());
            }
            return contents.isEmpty() ? List.of() : List.of(new ViewGroup<>(contents));
        }
        if (machine instanceof HalahalaUrnBlockEntity urn) {
            return urn.catalyst().isEmpty() ? List.of() : List.of(new ViewGroup<>(List.of(urn.catalyst().copy())));
        }
        if (!(machine instanceof DevourerChestBlockEntity chest)) return null;
        if (!chest.ready() || chest.isLocked() && !accessor.getPlayer().getUUID().equals(chest.getOwner())) return List.of();
        var stacks = new ArrayList<ItemStack>();
        var counts = new long[PREVIEW_LIMIT];
        for (var entry : chest.getChest().storageItems.entrySet()) {
            if (entry.getValue() <= 0) continue;
            counts[stacks.size()] = entry.getValue();
            stacks.add(entry.getKey().getStack().copyWithCount(1));
            if (stacks.size() == PREVIEW_LIMIT) break;
        }
        if (stacks.isEmpty()) return List.of();
        var group = new ViewGroup<>(stacks);
        group.getExtraData().putLongArray("counts", counts);
        return List.of(group);
    }

    @Override
    public List<ClientViewGroup<ItemView>> getClientGroups(Accessor<?> accessor, List<ViewGroup<ItemStack>> groups) {
        return ClientViewGroup.map(groups, ItemView::new, (group, view) -> {
            var counts = group.getExtraData().getLongArray("counts");
            for (int i = 0; i < Math.min(view.views.size(), counts.length); i++) {
                if (counts[i] > 1) view.views.get(i).amountText(Long.toString(counts[i]));
            }
        });
    }
}
