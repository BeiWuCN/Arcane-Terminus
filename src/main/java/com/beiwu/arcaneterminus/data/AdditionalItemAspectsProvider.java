package com.beiwu.arcaneterminus.data;

import com.beiwu.arcaneterminus.aspect.AdditionalItemAspects;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.conditions.ItemExistsCondition;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.concurrent.CompletableFuture;

import static com.beiwu.arcaneterminus.registry.ATAspects.*;
import static com.leclowndu93150.thaumaturge.api.aspect.TTAspects.*;

public final class AdditionalItemAspectsProvider extends DataMapProvider {
    private HolderGetter<IAspect> aspects;
    private Builder<AspectList, Item> items;

    public AdditionalItemAspectsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    public String getName() {
        return "Arcane Terminus additional item aspects";
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        aspects = provider.lookupOrThrow(IAspect.REGISTRY_KEY);
        items = builder(AdditionalItemAspects.TYPE);
        minecraft();
        thaumaturge();
        ae2();
        thaumicEnergistics();
        botania();
        forgottenRelicsPlus();
        create();
        createThaumaturgy();
        thaumaturgeTinkers();
        new AnvilCraftItemAspects(aspects, this::add).gather();
    }

    private void minecraft() {
        add("minecraft:clock", a(SPATIOTEMPUS, 2));
        add("minecraft:compass", a(SPATIOTEMPUS, 1));
        add("minecraft:lodestone", a(SPATIOTEMPUS, 4));
        add("minecraft:recovery_compass", a(SPATIOTEMPUS, 8));
        add("minecraft:echo_shard", a(SPATIOTEMPUS, 2), a(TERMINUS, 4));
        add("minecraft:respawn_anchor", a(SPATIOTEMPUS, 24), a(TERMINUS, 6));
        add("minecraft:ender_pearl", a(SPATIOTEMPUS, 4));
        add("minecraft:ender_eye", a(SPATIOTEMPUS, 8));
        add("minecraft:ender_chest", a(SPATIOTEMPUS, 16));
        add("minecraft:end_portal_frame", a(SPATIOTEMPUS, 16), a(COSMOS, 4));
        add("minecraft:chorus_fruit", a(SPATIOTEMPUS, 2));
        add("minecraft:shulker_shell", a(SPATIOTEMPUS, 2));
        add("minecraft:shulker_box", a(SPATIOTEMPUS, 4));
        add("minecraft:end_crystal", a(SPATIOTEMPUS, 8), a(COSMOS, 16), a(TERMINUS, 4));
        add("minecraft:dragon_egg", a(SPATIOTEMPUS, 16), a(COSMOS, 24), a(INFINITAS, 8), a(TERMINUS, 32));
        add("minecraft:nether_star", a(COSMOS, 24), a(TERMINUS, 8));
        add("minecraft:beacon", a(COSMOS, 24));
        add("minecraft:daylight_detector", a(COSMOS, 1));
        add("minecraft:wither_rose", a(TERMINUS, 1));
        add("minecraft:wither_skeleton_skull", a(TERMINUS, 3));
        add("minecraft:sculk_catalyst", a(TERMINUS, 4));
        add("minecraft:recovery_compass", a(TERMINUS, 24));
        add("minecraft:totem_of_undying", a(TERMINUS, 8));
        add("minecraft:dragon_breath", a(TERMINUS, 2));
        add("minecraft:dragon_head", a(TERMINUS, 16));
        add("minecraft:bedrock", a(TERMINUS, 16));
        add("minecraft:reinforced_deepslate", a(SPATIOTEMPUS, 4));
        for (DyeColor color : DyeColor.values()) {
            add("minecraft:" + color.getName() + "_shulker_box", a(SPATIOTEMPUS, 4));
        }
    }

    private void thaumaturge() {
        add("thaumaturge:celestial_notes", a(COSMOS, 4));
        add("thaumaturge:mirror", a(SPATIOTEMPUS, 12));
        add("thaumaturge:mirror_essentia", a(SPATIOTEMPUS, 12));
        add("thaumaturge:hand_mirror", a(SPATIOTEMPUS, 8));
        add("thaumaturge:eldritch_eye", a(SPATIOTEMPUS, 8), a(COSMOS, 4));
        add("thaumaturge:void_siphon", a(SPATIOTEMPUS, 12), a(TERMINUS, 8));
        add("thaumaturge:void_seed", a(TERMINUS, 2));
        add("thaumaturge:ingot_void", a(TERMINUS, 4));
        add("thaumaturge:plate_void", a(TERMINUS, 4));
        add("thaumaturge:metal_void", a(TERMINUS, 36));
        add("thaumaturge:jar_void", a(TERMINUS, 4));
        add("thaumaturge:smelter_void", a(TERMINUS, 12));
        add("thaumaturge:causality_collapser", a(SPATIOTEMPUS, 16), a(TERMINUS, 8));
        add("thaumaturge:node_stabilizer", a(SPATIOTEMPUS, 2));
        add("thaumaturge:node_stabilizer_advanced", a(SPATIOTEMPUS, 6));
        add("thaumaturge:everfull_urn", a(INFINITAS, 16));
        add("thaumaturge:jar_creative", a(INFINITAS, 12));
    }

    private void ae2() {
        add("ae2:sky_dust", a(COSMOS, 1));
        add("ae2:sky_stone_block", a(COSMOS, 2));
        add("ae2:smooth_sky_stone_block", a(COSMOS, 2));
        add("ae2:sky_stone_brick", a(COSMOS, 2));
        add("ae2:sky_stone_small_brick", a(COSMOS, 2));
        add("ae2:meteorite_compass", a(COSMOS, 4), a(SPATIOTEMPUS, 2));
        add("ae2:ender_dust", a(SPATIOTEMPUS, 1));
        add("ae2:fluix_pearl", a(SPATIOTEMPUS, 2));
        add("ae2:singularity", a(SPATIOTEMPUS, 32), a(VACUOS, 24));
        add("ae2:quantum_entangled_singularity", a(SPATIOTEMPUS, 16), a(VINCULUM, 16));
        add("ae2:quantum_link", a(SPATIOTEMPUS, 16));
        add("ae2:quantum_ring", a(SPATIOTEMPUS, 8));
        add("ae2:spatial_pylon", a(SPATIOTEMPUS, 6));
        add("ae2:spatial_io_port", a(SPATIOTEMPUS, 16));
        add("ae2:spatial_anchor", a(SPATIOTEMPUS, 48));
        add("ae2:spatial_cell_component_2", a(SPATIOTEMPUS, 8));
        add("ae2:spatial_cell_component_16", a(SPATIOTEMPUS, 24));
        add("ae2:spatial_cell_component_128", a(SPATIOTEMPUS, 72));
        add("ae2:spatial_storage_cell_2", a(SPATIOTEMPUS, 8));
        add("ae2:spatial_storage_cell_16", a(SPATIOTEMPUS, 24));
        add("ae2:spatial_storage_cell_128", a(SPATIOTEMPUS, 72));
        add("ae2:void_card", a(TERMINUS, 1));
        add("ae2:creative_storage_cell", a(INFINITAS, 96));
        add("ae2:creative_energy_cell", a(INFINITAS, 128));
    }

    private void thaumicEnergistics() {
        add("thaumicenergisticsce:wireless_connector", a(SPATIOTEMPUS, 4));
        add("thaumicenergisticsce:wireless_arcane_crafting_terminal", a(SPATIOTEMPUS, 4));
        add("thaumicenergisticsce:wireless_essentia_terminal", a(SPATIOTEMPUS, 4));
        add("thaumicenergisticsce:essentia_cell_creative", a(INFINITAS, 96));
    }

    private void botania() {
        add("botania:mana_pearl", a(SPATIOTEMPUS, 1));
        add("botania:diluted_ender_essence", a(SPATIOTEMPUS, 1));
        add("botania:pure_ender_essence", a(SPATIOTEMPUS, 4), a(ALIENIS, 8));
        add("botania:ender_hand", a(SPATIOTEMPUS, 8));
        add("botania:ender_eye_block", a(SPATIOTEMPUS, 4));
        add("botania:mana_mirror", a(SPATIOTEMPUS, 12));
        add("botania:hourglass", a(SPATIOTEMPUS, 4));
        add("botania:lens_warp", a(SPATIOTEMPUS, 6));
        add("botania:alfheim_portal", a(SPATIOTEMPUS, 24));
        add("botania:spectranthemum", a(SPATIOTEMPUS, 6));
        add("botania:floating_spectranthemum", a(SPATIOTEMPUS, 6));
        add("botania:world_seed", a(SPATIOTEMPUS, 4));
        add("botania:black_hole_talisman", a(SPATIOTEMPUS, 24), a(VACUOS, 24));
        add("botania:flugel_eye", a(SPATIOTEMPUS, 48));
        add("botania:loki_ring", a(SPATIOTEMPUS, 24));
        add("botania:starfield", a(COSMOS, 8));
        add("botania:star_sword", a(COSMOS, 24));
        add("botania:frozen_star", a(COSMOS, 12));
        add("botania:tiny_planet", a(COSMOS, 12), a(SPATIOTEMPUS, 4));
        add("botania:tiny_planet_block", a(COSMOS, 12), a(SPATIOTEMPUS, 4));
        add("botania:infinite_fruit", a(INFINITAS, 16), a(VICTUS, 24));
        add("botania:creative_pool", a(INFINITAS, 128), a(PRAECANTATIO, 96), a(VACUOS, 64));
        add("botania:mana_void", a(TERMINUS, 2));
    }

    private void forgottenRelicsPlus() {
        add("forgotten_relics_plus:dimensional_mirror", a(SPATIOTEMPUS, 32));
        add("forgotten_relics_plus:superposition_ring", a(SPATIOTEMPUS, 24));
        add("forgotten_relics_plus:arcanum", a(SPATIOTEMPUS, 16));
        add("forgotten_relics_plus:edict_of_banishment", a(SPATIOTEMPUS, 12));
        add("forgotten_relics_plus:tome_of_predestiny", a(SPATIOTEMPUS, 12));
        add("forgotten_relics_plus:tome_of_lunar_flares", a(COSMOS, 32));
        add("forgotten_relics_plus:dark_sun_ring", a(COSMOS, 24));
        add("forgotten_relics_plus:omega_core", a(INFINITAS, 48), a(COSMOS, 32));
        add("forgotten_relics_plus:oblivion_stone", a(TERMINUS, 8));
        add("forgotten_relics_plus:devourer_of_the_void", a(SPATIOTEMPUS, 24), a(TERMINUS, 24));
    }

    private void create() {
        add("create:clockwork_bearing", a(SPATIOTEMPUS, 4));
        add("create:cuckoo_clock", a(SPATIOTEMPUS, 2));
        add("create:mysterious_cuckoo_clock", a(SPATIOTEMPUS, 4));
        add("create:pulse_timer", a(SPATIOTEMPUS, 1));
        add("create:creative_motor", a(INFINITAS, 64), a(MACHINA, 48));
        add("create:creative_crate", a(INFINITAS, 64), a(VACUOS, 48));
        add("create:creative_fluid_tank", a(INFINITAS, 64), a(AQUA, 48));
        add("create:creative_blaze_cake", a(INFINITAS, 32), a(IGNIS, 48));
    }

    private void createThaumaturgy() {
        add("create_thaumaturgy:mirror_frogport", a(SPATIOTEMPUS, 16));
        add("create_thaumaturgy:funnel_mirror", a(SPATIOTEMPUS, 12));
        add("create_thaumaturgy:fluid_mirror", a(SPATIOTEMPUS, 12));
        add("create_thaumaturgy:mirror_gate", a(SPATIOTEMPUS, 32));
        add("create_thaumaturgy:reality_anchor", a(SPATIOTEMPUS, 32));
        add("create_thaumaturgy:node_overclocker", a(SPATIOTEMPUS, 8));
        add("create_thaumaturgy:astral_gyroscopic_stabiliser", a(COSMOS, 16));
        add("create_thaumaturgy:void_drain", a(TERMINUS, 2));
    }

    private void thaumaturgeTinkers() {
        add("thaumaturgetinker:dislocator", a(SPATIOTEMPUS, 8));
        add("thaumaturgetinker:focus_dislocation", a(SPATIOTEMPUS, 16));
        add("thaumaturgetinker:focus_ender_chest", a(SPATIOTEMPUS, 12));
        add("thaumaturgetinker:focus_recall", a(SPATIOTEMPUS, 16));
        add("thaumaturgetinker:ender_shard", a(SPATIOTEMPUS, 2), a(ALIENIS, 4));
        add("thaumaturgetinker:placement_mirror", a(SPATIOTEMPUS, 12));
        add("thaumaturgetinker:warp_gate", a(SPATIOTEMPUS, 48), a(COSMOS, 16));
        add("thaumaturgetinker:sky_pearl", a(COSMOS, 12), a(SPATIOTEMPUS, 4));
        add("thaumaturgetinker:block_talisman", a(SPATIOTEMPUS, 16), a(VACUOS, 16));
        add("thaumaturgetinker:ichor_pouch", a(SPATIOTEMPUS, 32), a(VACUOS, 32));
        add("thaumaturgetinker:transvector_interface", a(SPATIOTEMPUS, 8));
    }

    private AspectInstance a(ResourceKey<IAspect> key, int amount) {
        return new AspectInstance(aspects.getOrThrow(key), amount);
    }

    private void add(String item, AspectInstance... entries) {
        ResourceLocation id = ResourceLocation.parse(item);
        items.add(id, AspectList.of(entries), false, new ItemExistsCondition(id));
    }
}
