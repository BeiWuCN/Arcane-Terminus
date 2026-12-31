package com.beiwu.arcaneterminus.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.compat.gauntlet.GauntletTier;
import com.beiwu.arcaneterminus.item.InfinitusCollectorItem;
import com.beiwu.arcaneterminus.item.InfinityWands;
import com.beiwu.arcaneterminus.registry.ATDataComponents;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.api.aspect.AspectChipsTooltip;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.mojang.datafixers.util.Either;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class ItemTooltips {
    private ItemTooltips() {}

    @SubscribeEvent
    public static void appendDescription(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || stack.has(DataComponents.HIDE_ADDITIONAL_TOOLTIP)) return;

        var style = WorkshopItemStyle.equipment(stack);
        var lines = event.getToolTip();
        if (style != null && !lines.isEmpty() && !stack.has(DataComponents.CUSTOM_NAME)) {
            lines.set(0, lines.getFirst().copy().withStyle(style.color));
        }
        String key;
        var tier = GauntletTier.of(stack);
        if (tier != null) {
            key = tier.nameKey() + ".flavor";
        } else if (InfinityWands.isCrystalMatrixNeutronium(stack)) {
            key = "tooltip.arcane_terminus.crystal_matrix_neutronium_wand";
        } else if (InfinityWands.isInfinityNeutronium(stack)) {
            key = "tooltip.arcane_terminus.infinity_neutronium_wand";
        } else {
            var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (!ArcaneTerminus.MODID.equals(id.getNamespace())) return;
            if (stack.getItem() instanceof InfinitusCollectorItem) id = ATItems.INFINITUS_COLLECTOR.getId();
            key = id.toLanguageKey("tooltip");
        }
        if (!I18n.exists(key)) return;

        var description = Component.translatable(key).withStyle(ChatFormatting.GRAY);
        if (!stack.is(ATItems.PULVIS_PHILOSOPHORUM)) description.withStyle(ChatFormatting.ITALIC);
        lines.add(description);
        if (tier != null) return;
        String effect = key + ".effect";
        if (I18n.exists(effect)) lines.add(Component.translatable(effect).withStyle(ChatFormatting.GRAY));
    }

    @SubscribeEvent
    public static void wrapCrucibleContents(RenderTooltipEvent.GatherComponents event) {
        var contents = event.getItemStack().get(ATDataComponents.CRUCIBLE_CONTENTS.get());
        if (contents == null) return;
        int columns = Math.max(1, (event.getScreenWidth() / 2 - 20) / 18);
        if (contents.size() <= columns) return;
        var elements = event.getTooltipElements().listIterator();
        while (elements.hasNext()) {
            if (!(elements.next().right().orElse(null) instanceof AspectChipsTooltip chips)
                    || chips.aspects() != contents) continue;
            elements.remove();
            var entries = contents.sortedByAmount();
            for (int start = 0; start < entries.size(); start += columns) {
                int end = Math.min(entries.size(), start + columns);
                elements.add(Either.right(new AspectChipsTooltip(AspectList.ofEntries(entries.subList(start, end)))));
            }
            return;
        }
    }
}
