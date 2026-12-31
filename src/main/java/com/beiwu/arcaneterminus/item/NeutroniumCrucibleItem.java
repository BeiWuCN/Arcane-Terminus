package com.beiwu.arcaneterminus.item;

import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATDataComponents;
import com.leclowndu93150.thaumaturge.api.aspect.AspectChipsTooltip;
import java.util.Optional;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public final class NeutroniumCrucibleItem extends BlockItem {
    public NeutroniumCrucibleItem(Properties properties) {
        super(ATBlocks.NEUTRONIUM_CRUCIBLE.get(), properties);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        var stored = stack.get(ATDataComponents.CRUCIBLE_CONTENTS.get());
        return stored == null || stored.isEmpty() ? Optional.empty() : Optional.of(new AspectChipsTooltip(stored));
    }
}
