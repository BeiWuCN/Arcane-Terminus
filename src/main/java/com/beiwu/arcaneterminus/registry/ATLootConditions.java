package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.loot.LuckChanceCondition;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ATLootConditions {
    public static final DeferredRegister<LootItemConditionType> LOOT_CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, ArcaneTerminus.MODID);

    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> LUCK_CHANCE =
            LOOT_CONDITIONS.register("luck_chance", () -> new LootItemConditionType(LuckChanceCondition.CODEC));

    private ATLootConditions() {
    }
}
