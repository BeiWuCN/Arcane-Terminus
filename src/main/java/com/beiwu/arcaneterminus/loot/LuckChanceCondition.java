package com.beiwu.arcaneterminus.loot;

import com.beiwu.arcaneterminus.registry.ATLootConditions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public final class LuckChanceCondition implements LootItemCondition, LootItemCondition.Builder {
    public static final MapCodec<LuckChanceCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(LuckChanceCondition::chance),
                    Codec.FLOAT.optionalFieldOf("luck_scale", 1.0F).forGetter(LuckChanceCondition::luckScale))
            .apply(instance, LuckChanceCondition::new));

    private final float chance;
    private final float luckScale;

    public LuckChanceCondition(float chance, float luckScale) {
        this.chance = chance;
        this.luckScale = luckScale;
    }

    public float chance() {
        return chance;
    }

    public float luckScale() {
        return luckScale;
    }

    @Override
    public boolean test(LootContext context) {
        // Brushing does not fill the LUCK parameter, so read the player's luck attribute too.
        float luck = context.getLuck();
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (entity instanceof LivingEntity living) {
            luck += (float) living.getAttributeValue(Attributes.LUCK);
        }
        float scaled = chance * Math.max(0.0F, 1.0F + luck * luckScale);
        return context.getRandom().nextFloat() < Math.min(1.0F, scaled);
    }

    @Override
    public LootItemConditionType getType() {
        return ATLootConditions.LUCK_CHANCE.get();
    }

    @Override
    public LootItemCondition build() {
        return this;
    }
}
