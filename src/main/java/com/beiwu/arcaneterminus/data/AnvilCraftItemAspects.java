package com.beiwu.arcaneterminus.data;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;

import java.util.Arrays;
import java.util.function.BiConsumer;

import static com.beiwu.arcaneterminus.registry.ATAspects.*;
import static com.leclowndu93150.thaumaturge.api.aspect.TTAspects.*;

final class AnvilCraftItemAspects {
    private final HolderGetter<IAspect> aspects;
    private final BiConsumer<String, AspectInstance[]> output;

    AnvilCraftItemAspects(HolderGetter<IAspect> aspects, BiConsumer<String, AspectInstance[]> output) {
        this.aspects = aspects;
        this.output = output;
    }

    void gather() {
        metals();
        minerals();
        building();
        food();
        equipment();
        engineering();
        exoticMatter();
        celestialForging();
    }

    private AspectInstance a(ResourceKey<IAspect> key, int amount) {
        return new AspectInstance(aspects.getOrThrow(key), amount);
    }

    private void add(String paths, AspectInstance... entries) {
        for (String path : paths.split(" ")) output.accept("anvilcraft:" + path, entries);
    }

    private static AspectInstance[] scale(int factor, AspectInstance... entries) {
        return Arrays.stream(entries).map(entry -> entry.withAmount(entry.amount() * factor))
                .toArray(AspectInstance[]::new);
    }

    private void storage(String material, AspectInstance... unit) {
        add(material, unit);
        add(material + "_block", scale(9, unit));
    }

    private void metal(String material, AspectInstance... nugget) {
        add(material + "_nugget", nugget);
        add(material + "_ingot", scale(9, nugget));
        add(material + "_block", scale(81, nugget));
    }

    private void metals() {
        for (String metal : new String[]{"lead", "silver", "tin", "titanium", "tungsten", "uranium", "zinc"}) {
            add("deepslate_" + metal + "_ore", a(TERRA, 8), a(METALLUM, 6));
            storage("raw_" + metal, a(METALLUM, 6), a(TERRA, 2));
        }
        for (String metal : new String[]{"tin", "zinc", "lead", "silver", "titanium", "tungsten", "uranium",
                "plutonium", "bronze"}) {
            add(metal + "_pressure_plate", a(METALLUM, 12), a(SENSUS, 4), a(MACHINA, 2));
        }
        metal("tin", a(METALLUM, 1));
        metal("zinc", a(METALLUM, 1));
        metal("lead", a(METALLUM, 1), a(TERRA, 1));
        metal("silver", a(METALLUM, 1), a(DESIDERIUM, 1));
        metal("titanium", a(METALLUM, 1), a(PRAEMUNIO, 1));
        metal("tungsten", a(METALLUM, 2));
        metal("uranium", a(METALLUM, 1), a(POTENTIA, 1));
        metal("plutonium", a(METALLUM, 1), a(POTENTIA, 2), a(PERDITIO, 1));
        metal("bronze", a(METALLUM, 1), a(FABRICO, 1));
        metal("royal_steel", a(METALLUM, 2), a(ORDO, 1), a(DESIDERIUM, 1));
        metal("cursed_gold", a(METALLUM, 1), a(DESIDERIUM, 1), a(VITIUM, 1));
        metal("enchanted_gold", a(METALLUM, 1), a(DESIDERIUM, 1), a(PRAECANTATIO, 1));
        metal("ember_metal", a(METALLUM, 2), a(IGNIS, 2), a(POTENTIA, 1));
        metal("frost_metal", a(METALLUM, 2), a(GELUM, 2), a(ORDO, 1));
        metal("transcendium", a(METALLUM, 3), a(PERMUTATIO, 2), a(ORDO, 1), a(SPATIOTEMPUS, 1));
        add("magnet_ingot", a(METALLUM, 8), a(VINCULUM, 4));
        add("magnet_block", a(METALLUM, 72), a(VINCULUM, 36));
        add("hollow_magnet_block", a(METALLUM, 64), a(VINCULUM, 32));
        add("exposed_copper_pressure_plate weathered_copper_pressure_plate oxidized_copper_pressure_plate",
                a(METALLUM, 10), a(SENSUS, 4), a(MACHINA, 2), a(PERDITIO, 2));
        add("heated_netherite_block heated_tungsten_block", a(METALLUM, 81), a(IGNIS, 8));
        add("redhot_netherite_block redhot_tungsten_block", a(METALLUM, 81), a(IGNIS, 16));
        add("glowing_netherite_block glowing_tungsten_block", a(METALLUM, 81), a(IGNIS, 24), a(LUX, 8));
        add("incandescent_netherite_block incandescent_tungsten_block", a(METALLUM, 81), a(IGNIS, 32), a(LUX, 16));
        add("overheated_ember_metal_block", a(METALLUM, 162), a(IGNIS, 192), a(POTENTIA, 81));
    }

    private void cutMetal(String material, AspectInstance... slab) {
        String prefix = "cut_" + material;
        add(prefix + "_slab", slab);
        add(prefix + "_block " + prefix + "_pillar " + prefix + "_stairs", scale(2, slab));
    }

    private void building() {
        cutMetal("bronze", a(METALLUM, 8), a(FABRICO, 4));
        cutMetal("royal_steel", a(METALLUM, 16), a(ORDO, 8), a(DESIDERIUM, 4));
        cutMetal("ember_metal", a(METALLUM, 16), a(IGNIS, 16), a(POTENTIA, 8));
        cutMetal("frost_metal", a(METALLUM, 16), a(GELUM, 16), a(ORDO, 8));
        add("smooth_royal_steel_block", a(METALLUM, 32), a(ORDO, 16), a(DESIDERIUM, 8));
        add("chiseled_bronze_block", a(METALLUM, 16), a(FABRICO, 8));
        add("ember_deco_block ember_deco_outline", a(IGNIS, 1));
        add("frost_deco_block frost_deco_outline", a(GELUM, 1));
        add("transcendence_deco_block transcendence_deco_outline", a(METALLUM, 1));
        for (DyeColor color : DyeColor.values()) {
            String concrete = color.getName() + "_reinforced_concrete";
            add(color.getName() + "_cement_bucket", a(METALLUM, 8), a(TERRA, 8), a(AQUA, 4), a(VINCULUM, 2));
            add(concrete + "_slab", a(TERRA, 2), a(METALLUM, 1), a(PRAEMUNIO, 1));
            add(concrete + " " + concrete + "_stairs " + concrete + "_wall", a(TERRA, 4), a(METALLUM, 2), a(PRAEMUNIO, 2));
        }
        add("arrow check_mark cross_mark question_mark exclamation_mark", a(SENSUS, 2), a(COGNITIO, 1));
        add("monolith monolith_line", a(TERRA, 8), a(ORDO, 4), a(COGNITIO, 2));
        add("giant_monolith_line", a(TERRA, 16), a(ORDO, 8), a(COGNITIO, 4));
        add("giant_monolith_core", a(METALLUM, 64), a(FABRICO, 24), a(COGNITIO, 24), a(ORDO, 16));
    }

    private void minerals() {
        storage("ruby", a(VITREUS, 6), a(IGNIS, 4), a(DESIDERIUM, 4));
        storage("sapphire", a(VITREUS, 6), a(AQUA, 4), a(DESIDERIUM, 4));
        storage("topaz", a(VITREUS, 6), a(POTENTIA, 4), a(DESIDERIUM, 4));
        storage("exp_gem", a(COGNITIO, 8), a(VITREUS, 4));
        storage("earth_core_shard", a(TERRA, 8), a(IGNIS, 6), a(METALLUM, 4));
        storage("resin", a(HERBA, 3), a(VINCULUM, 2));
        storage("levitation_powder", a(VOLATUS, 4), a(AER, 2));
        add("hardened_resin", a(HERBA, 3), a(VITREUS, 2), a(VINCULUM, 2));
        add("mob_amber_block", a(VITREUS, 16), a(BESTIA, 12), a(VINCULUM, 12));
        add("resentful_amber_block", a(VITREUS, 16), a(SPIRITUS, 12), a(AVERSIO, 8));
        add("earth_core_shard_ore", a(TERRA, 12), a(IGNIS, 6), a(METALLUM, 4));
        add("mineral_fountain", a(TERRA, 16), a(AQUA, 12), a(METALLUM, 12));
        add("geode", a(TERRA, 8), a(VITREUS, 8));
        add("chromatic_stone", a(TERRA, 6), a(LUX, 4), a(SENSUS, 2));
        add("lunar_soil", a(TERRA, 4), a(COSMOS, 1));
        add("lunar_rock", a(TERRA, 8), a(COSMOS, 2));
        add("sturdy_deepslate", a(TERRA, 12), a(PRAEMUNIO, 4));
        add("ruins_block", a(TERRA, 8), a(COGNITIO, 2));
        add("void_stone", a(TERRA, 8), a(VACUOS, 6));
        add("end_dust", a(ALIENIS, 4), a(TERRA, 2), a(SPATIOTEMPUS, 1));
        add("nether_dust", a(TERRA, 2), a(IGNIS, 4));
        add("cinerite", a(TERRA, 3), a(IGNIS, 1));
        add("quartz_sand", a(VITREUS, 3), a(TERRA, 1));
        add("lime_powder", a(TERRA, 2), a(PERDITIO, 1));
        add("wood_fiber", a(HERBA, 2));
        add("ancient_sea_reef", a(AQUA, 6), a(HERBA, 4), a(TERRA, 2));
        add("sponge_gemmule", a(AQUA, 4), a(VICTUS, 2));
        add("legacy_essence", a(COGNITIO, 16), a(PRAECANTATIO, 8), a(SPIRITUS, 4));
        add("exp_bucket", a(METALLUM, 8), a(COGNITIO, 16), a(AQUA, 4));
        add("melt_gem_bucket", a(METALLUM, 8), a(VITREUS, 12), a(IGNIS, 8), a(DESIDERIUM, 6));
        add("oil_bucket", a(METALLUM, 8), a(POTENTIA, 12), a(TENEBRAE, 6));
        add("hydrogen_bucket", a(METALLUM, 8), a(AER, 8), a(IGNIS, 4));
        add("oxygen_bucket", a(METALLUM, 8), a(AER, 8), a(VICTUS, 4));
        add("deuterium_bucket", a(METALLUM, 8), a(AQUA, 8), a(POTENTIA, 8));
        add("helium_bucket", a(METALLUM, 8), a(AER, 8), a(VOLATUS, 4));
        add("krypton_bucket xenon_bucket", a(METALLUM, 8), a(AER, 8), a(LUX, 4));
        add("primordial_matter_bucket", a(METALLUM, 8), a(PERMUTATIO, 24), a(COSMOS, 12), a(AQUA, 8));
    }

    private void food() {
        add("cocoa_butter cocoa_liquor cocoa_powder", a(HERBA, 2), a(DESIDERIUM, 1));
        add("cream", a(VICTUS, 2), a(DESIDERIUM, 1));
        add("cream_block", a(VICTUS, 16), a(DESIDERIUM, 8));
        add("flour", a(HERBA, 2));
        add("dough", a(HERBA, 2), a(AQUA, 1));
        add("tin_can", a(METALLUM, 4), a(VACUOS, 2));
        add("canned_food", a(METALLUM, 4), a(VICTUS, 6));
        add("beef_mushroom_stew", a(VICTUS, 8), a(BESTIA, 4), a(HERBA, 4));
        add("crab_claw", a(BESTIA, 4), a(AQUA, 2));
        add("seeds_pack", a(HERBA, 8), a(VICTUS, 4));
        add("cake_base_block", a(HERBA, 6), a(VICTUS, 4));
        add("cake_block large_cake", a(VICTUS, 16), a(DESIDERIUM, 8), a(HERBA, 8));
        add("honey_cream_block berry_cream_block matcha_cream_block chocolate_cream_block", a(VICTUS, 12),
                a(DESIDERIUM, 8), a(HERBA, 4));
        add("honey_cake_block berry_cake_block matcha_cake_block chocolate_cake_block", a(VICTUS, 20),
                a(DESIDERIUM, 12), a(HERBA, 10));
        add("chocolate white_chocolate black_chocolate", a(VICTUS, 2), a(DESIDERIUM, 2), a(HERBA, 1));
        add("chocolate_block white_chocolate_block black_chocolate_block black_white_chocolate_block", a(VICTUS, 18),
                a(DESIDERIUM, 18), a(HERBA, 9));
        add("chocolate_slab white_chocolate_slab black_chocolate_slab", a(VICTUS, 9), a(DESIDERIUM, 9), a(HERBA, 4));
        add("chocolate_stairs white_chocolate_stairs black_chocolate_stairs", a(VICTUS, 18), a(DESIDERIUM, 18),
                a(HERBA, 9));
        add("pill", a(ALKIMIA, 4), a(VICTUS, 2));
        add("pill_box", a(VACUOS, 8), a(ALKIMIA, 4));
    }

    private void equipment() {
        add("guide_book", a(COGNITIO, 8), a(FABRICO, 4));
        add("amulet_box", a(VACUOS, 12), a(VINCULUM, 8), a(PRAECANTATIO, 4));
        add("abnormal_amulet", a(PRAEMUNIO, 8), a(ALKIMIA, 6), a(VICTUS, 4));
        add("anvil_amulet", a(PRAEMUNIO, 8), a(METALLUM, 6), a(VINCULUM, 4));
        add("armadillo_amulet", a(PRAEMUNIO, 8), a(BESTIA, 6), a(TERRA, 4));
        add("cat_amulet dog_amulet", a(PRAEMUNIO, 6), a(BESTIA, 8), a(VINCULUM, 4));
        add("comrade_amulet", a(PRAEMUNIO, 8), a(HUMANUS, 6), a(VINCULUM, 6));
        add("emerald_amulet", a(DESIDERIUM, 8), a(HUMANUS, 6), a(VITREUS, 4));
        add("feather_amulet", a(VOLATUS, 8), a(PRAEMUNIO, 6), a(AER, 4));
        add("ruby_amulet", a(IGNIS, 8), a(PRAEMUNIO, 6), a(AVERSIO, 4));
        add("sapphire_amulet", a(AQUA, 8), a(PRAEMUNIO, 6), a(MOTUS, 4));
        add("topaz_amulet", a(POTENTIA, 8), a(PRAEMUNIO, 6), a(INSTRUMENTUM, 4));
        add("silence_amulet", a(SENSUS, 8), a(PRAEMUNIO, 6), a(TENEBRAE, 4));
        add("gem_amulet", a(PRAEMUNIO, 16), a(VITREUS, 12), a(IGNIS, 8), a(AQUA, 8), a(POTENTIA, 8), a(DESIDERIUM, 8));
        add("nature_amulet", a(BESTIA, 16), a(PRAEMUNIO, 16), a(HERBA, 8), a(SENSUS, 8));
        add("multitool", a(INSTRUMENTUM, 24), a(FABRICO, 12), a(METALLUM, 8));
        add("anvil_railgun", a(AVERSIO, 24), a(MOTUS, 24), a(METALLUM, 16), a(POTENTIA, 16));
        add("laser_gun", a(AVERSIO, 16), a(LUX, 16), a(POTENTIA, 12));
        add("tesla_gun", a(AVERSIO, 16), a(POTENTIA, 24), a(AER, 8));
        add("ember_metal_heavy_halberd", a(AVERSIO, 32), a(METALLUM, 24), a(IGNIS, 24));
        add("frost_metal_heavy_halberd", a(AVERSIO, 32), a(METALLUM, 24), a(GELUM, 24));
        add("transcendence_heavy_halberd", a(AVERSIO, 64), a(METALLUM, 48), a(IGNIS, 24), a(GELUM, 24),
                a(SPATIOTEMPUS, 16));
        add("transcendence_anvil_hammer", a(INSTRUMENTUM, 48), a(FABRICO, 32), a(METALLUM, 32), a(AVERSIO, 24),
                a(SPATIOTEMPUS, 16));
        add("transcendence_dragon_rod", a(INSTRUMENTUM, 48), a(ALIENIS, 32), a(MOTUS, 16), a(SPATIOTEMPUS, 16));
        add("transcendence_resonator", a(INSTRUMENTUM, 48), a(MOTUS, 24), a(PERDITIO, 16), a(SPATIOTEMPUS, 16));
        add("weatherproof_core", a(PRAEMUNIO, 32), a(POTENTIA, 24), a(AER, 16), a(COSMOS, 12));
        add("weatherproof_spacesuit_helmet", a(PRAEMUNIO, 24), a(AER, 16), a(SENSUS, 12), a(COSMOS, 8));
        add("weatherproof_spacesuit_chestplate", a(PRAEMUNIO, 32), a(POTENTIA, 24), a(COSMOS, 12));
        add("weatherproof_spacesuit_leggings", a(PRAEMUNIO, 24), a(VACUOS, 16), a(COSMOS, 8));
        add("weatherproof_spacesuit_boots", a(PRAEMUNIO, 20), a(MOTUS, 16), a(VOLATUS, 8), a(COSMOS, 8));
        add("royal_steel_upgrade_smithing_template", a(FABRICO, 8), a(COGNITIO, 8), a(METALLUM, 4));
        add("ember_metal_upgrade_smithing_template", a(FABRICO, 12), a(COGNITIO, 8), a(IGNIS, 8));
        add("frost_metal_upgrade_smithing_template", a(FABRICO, 12), a(COGNITIO, 8), a(GELUM, 8));
        add("deformation_smithing_template permutation_smithing_template", a(FABRICO, 8), a(COGNITIO, 8),
                a(PERMUTATIO, 8));
        add("two_to_one_smithing_template", a(FABRICO, 8), a(COGNITIO, 8), a(VINCULUM, 4));
        add("four_to_one_smithing_template", a(FABRICO, 12), a(COGNITIO, 8), a(VINCULUM, 8));
        add("eight_to_one_smithing_template", a(FABRICO, 16), a(COGNITIO, 8), a(VINCULUM, 16));
    }

    private void engineering() {
        add("crushing_table", a(INSTRUMENTUM, 8), a(PERDITIO, 6), a(TERRA, 4));
        add("sifting_table", a(INSTRUMENTUM, 8), a(ORDO, 6), a(FABRICO, 4));
        add("unpacking_table", a(INSTRUMENTUM, 8), a(PERMUTATIO, 6), a(VACUOS, 4));
        add("giant_anvil", a(METALLUM, 96), a(INSTRUMENTUM, 36), a(PERDITIO, 24));
        add("large_cauldron", a(METALLUM, 48), a(VACUOS, 24), a(ALKIMIA, 12));
        add("large_crate", a(VACUOS, 48), a(HERBA, 16), a(FABRICO, 8));
        add("large_fluid_tank", a(VACUOS, 64), a(AQUA, 16), a(METALLUM, 16));
        add("glass_pipe", a(VITREUS, 4), a(MOTUS, 2));
        add("burning_heater", a(IGNIS, 24), a(MACHINA, 8), a(POTENTIA, 8));
        add("capacitor", a(POTENTIA, 12), a(METALLUM, 6), a(MACHINA, 4));
        add("empty_supercapacitor", a(VACUOS, 24), a(METALLUM, 16), a(MACHINA, 12));
        add("supercapacitor", a(POTENTIA, 64), a(METALLUM, 16), a(MACHINA, 12));
        add("discharger", a(POTENTIA, 16), a(MOTUS, 8), a(MACHINA, 8));
        add("power_converter_small", a(MACHINA, 8), a(POTENTIA, 8), a(PERMUTATIO, 4));
        add("power_converter_middle", a(MACHINA, 16), a(POTENTIA, 16), a(PERMUTATIO, 8));
        add("large_laser", a(LUX, 48), a(POTENTIA, 32), a(MACHINA, 24));
        add("ruby_prism", a(VITREUS, 12), a(LUX, 12), a(IGNIS, 4));
        add("acceleration_ring", a(MOTUS, 24), a(POTENTIA, 16), a(MACHINA, 12));
        add("deflection_ring", a(MOTUS, 16), a(PERMUTATIO, 12), a(SENSUS, 8), a(MACHINA, 8));
        add("corrupted_beacon", a(VITIUM, 24), a(POTENTIA, 24), a(TENEBRAE, 16), a(COSMOS, 12));
        add("corrupted_beacon_activator", a(MACHINA, 16), a(POTENTIA, 16), a(VITIUM, 12));
        add("structure_tool", a(INSTRUMENTUM, 12), a(FABRICO, 8), a(ORDO, 8));
        add("structure_disk", a(COGNITIO, 16), a(ORDO, 12), a(FABRICO, 8));
        add("shulker_container", a(VACUOS, 48), a(ALIENIS, 16), a(SPATIOTEMPUS, 16));
        add("hyperdimension_terminal", a(SPATIOTEMPUS, 24), a(VINCULUM, 16), a(MACHINA, 12));
        add("hyperdimension_uploader", a(SPATIOTEMPUS, 32), a(MOTUS, 24), a(MACHINA, 16), a(VINCULUM, 12));
        add("hyperdimension_storage_station", a(SPATIOTEMPUS, 96), a(VACUOS, 128), a(INFINITAS, 48), a(MACHINA, 48));
        add("void_energy_collector", a(VACUOS, 64), a(POTENTIA, 64), a(MACHINA, 48));
        add("infinite_collector", a(INFINITAS, 64), a(POTENTIA, 128), a(MACHINA, 64), a(VACUOS, 48));
        add("creative_crate", a(INFINITAS, 64), a(VACUOS, 48));
        add("creative_fluid_tank", a(INFINITAS, 64), a(VACUOS, 48), a(AQUA, 32));
        add("creative_generator", a(INFINITAS, 64), a(POTENTIA, 64));
        add("creative_laser", a(INFINITAS, 64), a(LUX, 64), a(POTENTIA, 48));
    }

    private void exoticMatter() {
        add("negative_matter_nugget", a(VOLATUS, 1));
        storage("negative_matter", a(VOLATUS, 9));
        storage("void_matter", a(VACUOS, 12), a(PERMUTATIO, 6), a(PERDITIO, 4));
        storage("excited_state_void_matter", a(VACUOS, 16), a(POTENTIA, 12), a(COSMOS, 8), a(TERMINUS, 4),
                a(PERDITIO, 8));
        storage("multiphase_matter", a(PERMUTATIO, 16), a(ORDO, 8), a(POTENTIA, 4));
        add("multiphase_transcendium", a(PERMUTATIO, 32), a(METALLUM, 32), a(ORDO, 16), a(SPATIOTEMPUS, 12));
        add("transcendence_anvil", a(METALLUM, 96), a(INSTRUMENTUM, 48), a(FABRICO, 48), a(SPATIOTEMPUS, 32),
                a(IGNIS, 24), a(GELUM, 24));
        add("transcendence_smithing_table", a(FABRICO, 48), a(METALLUM, 32), a(PERMUTATIO, 32), a(SPATIOTEMPUS, 16));
        add("transcendence_grindstone", a(INSTRUMENTUM, 48), a(PERDITIO, 32), a(METALLUM, 24), a(SPATIOTEMPUS, 16));
        add("spectral_anvil", a(SPIRITUS, 48), a(ALIENIS, 48), a(INSTRUMENTUM, 48), a(METALLUM, 32),
                a(SPATIOTEMPUS, 32));
        add("neutronium_ingot", a(METALLUM, 32), a(COSMOS, 36), a(TERRA, 16));
        add("stable_neutronium_ingot", a(METALLUM, 32), a(COSMOS, 36), a(TERRA, 16), a(ORDO, 8), a(VOLATUS, 4));
        add("charged_neutronium_ingot", a(METALLUM, 32), a(COSMOS, 36), a(TERRA, 16), a(POTENTIA, 64));
        add("confined_neutronium_ingot", a(METALLUM, 48), a(COSMOS, 36), a(TERRA, 16), a(POTENTIA, 64),
                a(VINCULUM, 24));
        add("confinement_chamber", a(VINCULUM, 24), a(METALLUM, 16), a(VACUOS, 16));
        add("confined_space_anvilon", a(SPATIOTEMPUS, 64), a(VACUOS, 32), a(VINCULUM, 24), a(METALLUM, 16));
        add("confined_time_anvilon", a(SPATIOTEMPUS, 64), a(MOTUS, 32), a(VINCULUM, 24), a(METALLUM, 16));
        add("confined_mass_anvilon", a(TERRA, 64), a(COSMOS, 32), a(VINCULUM, 24), a(METALLUM, 16));
        add("confined_energy_anvilon", a(POTENTIA, 64), a(COSMOS, 32), a(VINCULUM, 24), a(METALLUM, 16));
        add("neutron_irradiator", a(MACHINA, 48), a(POTENTIA, 48), a(COSMOS, 32), a(PERMUTATIO, 32));
        add("space_overcompressor", a(SPATIOTEMPUS, 64), a(MACHINA, 48), a(VACUOS, 32), a(COSMOS, 16));
        add("spacetime_supercomputer", a(SPATIOTEMPUS, 128), a(COGNITIO, 96), a(MACHINA, 64), a(ORDO, 48));
        add("mass_energy_inverter", a(PERMUTATIO, 96), a(POTENTIA, 80), a(MACHINA, 48), a(COSMOS, 48));
        add("singularity_crystal", a(COSMOS, 192), a(SPATIOTEMPUS, 128), a(VACUOS, 96), a(VITREUS, 64),
                a(TERMINUS, 32));
        add("hypercube", a(SPATIOTEMPUS, 128), a(ORDO, 64), a(VACUOS, 48));
        add("menger_sponge", a(VACUOS, 96), a(INFINITAS, 16), a(AQUA, 32), a(ORDO, 24));
    }

    private void celestialForging() {
        add("black_hole", a(COSMOS, 256), a(SPATIOTEMPUS, 192), a(VACUOS, 192), a(TERMINUS, 128), a(TENEBRAE, 96));
        add("white_hole", a(COSMOS, 256), a(SPATIOTEMPUS, 192), a(LUX, 160), a(INFINITAS, 96), a(MOTUS, 96));
        add("celestial_forging_anvil", a(COSMOS, 320), a(SPATIOTEMPUS, 192), a(FABRICO, 192), a(METALLUM, 160),
                a(MACHINA, 144), a(INFINITAS, 64));
        add("celestial_forging_anvil_amplifier", a(COSMOS, 96), a(SPATIOTEMPUS, 64), a(POTENTIA, 64), a(MACHINA, 32));
        add("celestial_forging_anvil_interface_placeholder", a(METALLUM, 12), a(FABRICO, 8));
        add("celestial_forging_anvil_fluid_interface", a(AQUA, 16), a(VACUOS, 16), a(MACHINA, 12));
        add("celestial_forging_anvil_laser_interface", a(LUX, 16), a(POTENTIA, 16), a(MACHINA, 12));
        add("celestial_forging_anvil_logistics_interface", a(VACUOS, 16), a(MOTUS, 16), a(MACHINA, 12));
        add("celestial_forging_anvil_portal", a(SPATIOTEMPUS, 64), a(MOTUS, 32), a(ALIENIS, 24), a(VINCULUM, 16));
        add("stellar_ring_component", a(COSMOS, 48), a(MOTUS, 48), a(POTENTIA, 32), a(MACHINA, 24));
        add("stellar_evolution_accelerator_component", a(COSMOS, 64), a(SPATIOTEMPUS, 48), a(IGNIS, 32),
                a(TERMINUS, 16));
        add("wormhole_stabilizer_component", a(SPATIOTEMPUS, 80), a(VINCULUM, 48), a(COSMOS, 32), a(ORDO, 24));
        add("dyson_sphere_component", a(COSMOS, 48), a(LUX, 48), a(POTENTIA, 32));
        add("magnetar_coil_component", a(COSMOS, 48), a(VINCULUM, 48), a(POTENTIA, 48));
        add("penrose_sphere_component", a(COSMOS, 48), a(SPATIOTEMPUS, 32), a(POTENTIA, 32), a(TERMINUS, 16));
        add("matter_decompressor_component", a(COSMOS, 48), a(VACUOS, 32), a(PERMUTATIO, 32), a(SPATIOTEMPUS, 24));
        add("civilization_catalyst", a(HUMANUS, 64), a(COGNITIO, 64), a(FABRICO, 48), a(COSMOS, 32));
    }
}
