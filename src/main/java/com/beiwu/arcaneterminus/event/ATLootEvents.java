package com.beiwu.arcaneterminus.event;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.loot.LuckChanceCondition;
import com.beiwu.arcaneterminus.registry.ATItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class ATLootEvents {
    private static final ResourceLocation SUSPICIOUS_SAND =
            ResourceLocation.withDefaultNamespace("archaeology/suspicious_sand");

    private ATLootEvents() {
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (!SUSPICIOUS_SAND.equals(event.getName())) {
            return;
        }
        event.getTable().addPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(ATItems.AKASHIC_RECORDS.get()))
                .when(new LuckChanceCondition(0.0001F, 1.0F))
                .build());
    }
}
