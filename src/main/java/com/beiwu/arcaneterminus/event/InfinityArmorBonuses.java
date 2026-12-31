package com.beiwu.arcaneterminus.event;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.registry.TTAttributes;
import committee.nova.mods.avaritia.common.item.tools.InfinityArmorItem;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class InfinityArmorBonuses {
    @SubscribeEvent
    public static void addVisDiscount(ItemAttributeModifierEvent event) {
        if (!(event.getItemStack().getItem() instanceof InfinityArmorItem armor)) return;
        var slot = armor.getEquipmentSlot();
        var id = ArcaneTerminus.identifier("infinity_discount_" + slot.getName());
        event.addModifier(TTAttributes.VIS_DISCOUNT,
                new AttributeModifier(id, 0.2475, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.bySlot(slot));
    }
}
