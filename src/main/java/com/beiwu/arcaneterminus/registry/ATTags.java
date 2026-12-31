package com.beiwu.arcaneterminus.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ATTags {
    public static final TagKey<Item> CURIOSITIES = TagKey.create(Registries.ITEM, TTIds.rl("curiosities"));

    private ATTags() {
    }
}
