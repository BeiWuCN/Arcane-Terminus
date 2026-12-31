package com.beiwu.arcaneterminus.aspect;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.google.common.hash.Hashing;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class AdditionalItemAspects {
    public static final DataMapType<Item, AspectList> TYPE = DataMapType.builder(
            ArcaneTerminus.identifier("additional_aspects"), Registries.ITEM, AspectList.CODEC).build();

    private AdditionalItemAspects() {}

    @SubscribeEvent
    public static void register(RegisterDataMapTypesEvent event) {
        event.register(TYPE);
    }

    public static void apply(Map<Item, AspectList> resolved) {
        BuiltInRegistries.ITEM.getDataMap(TYPE).forEach((key, list) ->
                BuiltInRegistries.ITEM.getOptional(key).ifPresent(item -> resolved.merge(item, list, AspectList::merge)));
    }

    public static String fingerprint() {
        var values = new TreeMap<String, Integer>();
        BuiltInRegistries.ITEM.getDataMap(TYPE).forEach((key, list) -> {
            for (var entry : list.entries()) {
                var aspect = entry.aspect().unwrapKey().orElseThrow().location();
                values.put(key.location() + "/" + aspect, entry.amount());
            }
        });
        return Hashing.murmur3_128().hashString(values.toString(), StandardCharsets.UTF_8).toString();
    }
}
