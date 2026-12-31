package com.beiwu.arcaneterminus.aspect;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.aspect.AspectIndex;
import committee.nova.mods.avaritia.init.registry.ModDataComponents;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

import static com.leclowndu93150.thaumaturge.api.aspect.TTAspects.*;

public final class SingularityAspects {
    private final HolderGetter<IAspect> aspects;
    private final AspectList base;
    private final List<AspectIndex.Variant> variants = new ArrayList<>();

    private SingularityAspects(HolderLookup.Provider registries, AspectList base) {
        this.aspects = registries.lookupOrThrow(IAspect.REGISTRY_KEY);
        this.base = base;
    }

    public static List<AspectIndex.Variant> build(HolderLookup.Provider registries, AspectList base) {
        return new SingularityAspects(registries, base).build();
    }

    private List<AspectIndex.Variant> build() {
        material("iron", METALLUM, 96);
        material("copper", METALLUM, 72, POTENTIA, 24);
        material("gold", METALLUM, 64, DESIDERIUM, 56);
        material("netherite", METALLUM, 96, PRAEMUNIO, 64);
        material("coal", POTENTIA, 64, IGNIS, 48);
        material("redstone", POTENTIA, 72, MACHINA, 32);
        material("glowstone", LUX, 80, POTENTIA, 24);
        material("quartz", VITREUS, 64, ORDO, 32);
        material("amethyst_shard", VITREUS, 56, SENSUS, 48);
        material("diamond", VITREUS, 80, DESIDERIUM, 64);
        material("emerald", DESIDERIUM, 80, VITREUS, 48);
        material("lapis_lazuli", PRAECANTATIO, 56, SENSUS, 40);
        material("blue_ice", GELUM, 96, AQUA, 40);
        material("obsidian", TERRA, 72, PRAEMUNIO, 48);

        material("aluminum", METALLUM, 64, AER, 24);
        material("bronze", METALLUM, 80, INSTRUMENTUM, 32);
        material("electrum", METALLUM, 72, POTENTIA, 56);
        material("invar", METALLUM, 88, ORDO, 40);
        material("lead", METALLUM, 80, TERRA, 40);
        material("nickel", METALLUM, 80, VINCULUM, 24);
        material("osmium", METALLUM, 112, TERRA, 48);
        material("platinum", METALLUM, 96, DESIDERIUM, 56);
        material("refined_obsidian", PRAEMUNIO, 96, METALLUM, 72);
        material("silver", METALLUM, 72, LUX, 32);
        material("steel", METALLUM, 96, PRAEMUNIO, 40);
        material("tin", METALLUM, 64, PERMUTATIO, 24);
        material("uranium", POTENTIA, 96, VITIUM, 48);

        add(ArcaneTerminus.identifier("brass"), base.add(aspects.getOrThrow(METALLUM), 72)
                .add(aspects.getOrThrow(INSTRUMENTUM), 40));
        add(ArcaneTerminus.identifier("thaumium"), base.add(aspects.getOrThrow(METALLUM), 80)
                .add(aspects.getOrThrow(PRAECANTATIO), 64));
        add(ArcaneTerminus.identifier("void"), base.add(aspects.getOrThrow(METALLUM), 64)
                .add(aspects.getOrThrow(VACUOS), 80).add(aspects.getOrThrow(ALIENIS), 48));
        return List.copyOf(variants);
    }

    private void material(String name, ResourceKey<IAspect> key, int amount) {
        add(ResourceLocation.fromNamespaceAndPath("avaritia", name), base.add(aspects.getOrThrow(key), amount));
    }

    private void material(String name, ResourceKey<IAspect> first, int amount, ResourceKey<IAspect> second, int extra) {
        add(ResourceLocation.fromNamespaceAndPath("avaritia", name),
                base.add(aspects.getOrThrow(first), amount).add(aspects.getOrThrow(second), extra));
    }

    private void add(ResourceLocation id, AspectList list) {
        var matcher = DataComponentPredicate.builder().expect(ModDataComponents.SINGULARITY_ID.get(), id).build();
        variants.add(new AspectIndex.Variant(matcher, list));
    }
}
