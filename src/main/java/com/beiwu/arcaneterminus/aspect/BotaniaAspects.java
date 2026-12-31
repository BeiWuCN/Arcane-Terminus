package com.beiwu.arcaneterminus.aspect;

import com.beiwu.arcaneterminus.registry.ATAspects;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.aspect.AspectIndex;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class BotaniaAspects {
    private BotaniaAspects() {}

    public static void addCreativeTablet(HolderLookup.Provider registries, Map<Item, AspectList> resolved,
                                         Map<Item, List<AspectIndex.Variant>> variants) {
        var tablet = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("botania:mana_tablet")).orElse(null);
        if (tablet == null) return;

        var tag = new CompoundTag();
        tag.putBoolean("creative", true);
        tag.putInt("mana", 500_000);
        var matcher = DataComponentPredicate.builder().expect(DataComponents.CUSTOM_DATA, CustomData.of(tag)).build();
        var infinity = registries.lookupOrThrow(IAspect.REGISTRY_KEY).getOrThrow(ATAspects.INFINITAS);
        var base = resolved.getOrDefault(tablet, AspectList.EMPTY);
        var entries = new ArrayList<>(variants.getOrDefault(tablet, List.of()));
        entries.add(new AspectIndex.Variant(matcher, base.merge(AspectList.EMPTY.add(infinity, 64))));
        variants.put(tablet, entries);
    }
}
