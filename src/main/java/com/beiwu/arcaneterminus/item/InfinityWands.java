package com.beiwu.arcaneterminus.item;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.registry.ATWandParts;
import com.leclowndu93150.thaumaturge.api.wands.WandCap;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class InfinityWands {
    private InfinityWands() {
    }

    public static boolean hasInfinityCap(ItemStack stack) {
        if (com.beiwu.arcaneterminus.compat.gauntlet.GauntletTier.of(stack) != null || !(stack.getItem() instanceof ItemWand wand)) return false;
        var parts = wand.getParts(stack);
        return parts != null && parts.cap() == ATWandParts.INFINITY.get();
    }

    private static @Nullable WandCap neutroniumCap(ItemStack stack) {
        if (com.beiwu.arcaneterminus.compat.gauntlet.GauntletTier.of(stack) != null || !(stack.getItem() instanceof ItemWand wand)) return null;
        var parts = wand.getParts(stack);
        return parts != null && parts.rod() == ATWandParts.NEUTRONIUM.get() ? parts.cap() : null;
    }

    public static boolean isInfinityNeutronium(ItemStack stack) {
        var cap = neutroniumCap(stack);
        return cap != null && cap == ATWandParts.INFINITY.get();
    }

    public static boolean isCrystalMatrixNeutronium(ItemStack stack) {
        var cap = neutroniumCap(stack);
        return cap != null && cap == ATWandParts.CRYSTAL_MATRIX.get();
    }

    @SubscribeEvent
    public static void applyAttackDamage(ItemAttributeModifierEvent event) {
        var cap = neutroniumCap(event.getItemStack());
        if (cap == null) return;

        int damage;
        if (cap == ATWandParts.INFINITY.get()) damage = 1000;
        else if (cap == ATWandParts.CRYSTAL_MATRIX.get()) damage = 50;
        else return;

        event.replaceModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                damage - 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
    }

    public static String visReadout(ItemStack stack, String normalAmount) {
        return isInfinityNeutronium(stack) ? "∞" : normalAmount;
    }

    public static ItemStack create() {
        return createCharged(ATWandParts.INFINITY.get());
    }

    public static ItemStack createCrystalMatrix() {
        return createCharged(ATWandParts.CRYSTAL_MATRIX.get());
    }

    private static ItemStack createCharged(WandCap cap) {
        ItemStack stack = ItemWand.create(TTItems.WAND.get(), cap,
                ATWandParts.NEUTRONIUM.get(), false);
        stack.set(TTDataComponents.WAND_VIS.get(), ATWandParts.fullVis());
        return stack;
    }

    public static Component prismaticName() {
        String text = Component.translatable("item.arcane_terminus.infinity_neutronium_wand").getString();
        float phase = (System.currentTimeMillis() % 6000L) / 6000.0F;
        MutableComponent result = Component.empty();
        int character = 0;
        for (int offset = 0; offset < text.length();) {
            int point = text.codePointAt(offset);
            int color = Mth.hsvToRgb((phase + character * 0.055F) % 1.0F, 0.8F, 1.0F);
            result.append(Component.literal(new String(Character.toChars(point)))
                    .withStyle(style -> style.withColor(color)));
            offset += Character.charCount(point);
            character++;
        }
        return result;
    }
}
