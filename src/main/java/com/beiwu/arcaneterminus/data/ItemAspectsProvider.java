package com.beiwu.arcaneterminus.data;

import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.api.aspect.AspectDataMaps;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import committee.nova.mods.avaritia.init.registry.ModBlocks;
import committee.nova.mods.avaritia.init.registry.ModItems;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.concurrent.CompletableFuture;

import static com.beiwu.arcaneterminus.registry.ATAspects.*;
import static com.leclowndu93150.thaumaturge.api.aspect.TTAspects.*;

public final class ItemAspectsProvider extends DataMapProvider {
    private HolderGetter<IAspect> aspects;
    private Builder<AspectList, Item> items;

    public ItemAspectsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    public String getName() {
        return "Arcane Terminus item aspects";
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        aspects = provider.lookupOrThrow(IAspect.REGISTRY_KEY);
        items = builder(AspectDataMaps.BASE_ASPECTS);
        materials();
        machines();
        tools();
        infinityEquipment();
        arcaneMaterials();
        relics();
        arcaneMachines();
        creativeJar();
    }

    private void materials() {
        var blazeCube = add(ModItems.blaze_cube, a(IGNIS, 48), a(POTENTIA, 24), a(MORTUUS, 12), a(METALLUM, 8));
        put(ModBlocks.blaze_cube_block, scale(blazeCube, 9));
        var diamondLattice = add(ModItems.diamond_lattice, a(VITREUS, 36), a(DESIDERIUM, 24), a(ORDO, 12),
                a(METALLUM, 6));
        put(ModBlocks.diamond_lattice_block, scale(diamondLattice, 9));
        var crystalMatrixIngot = add(ModItems.crystal_matrix_ingot, a(VITREUS, 54), a(ORDO, 36),
                a(PRAECANTATIO, 24), a(DESIDERIUM, 24), a(METALLUM, 12));
        put(ModBlocks.crystal_matrix, scale(crystalMatrixIngot, 9));
        put(ATItems.CRYSTAL_MATRIX_PLATE, crystalMatrixIngot);
        add(ModItems.neutron_pile, a(COSMOS, 1));
        var neutronNugget = add(ModItems.neutron_nugget, a(COSMOS, 9), a(METALLUM, 4), a(TERRA, 2));
        var neutronIngot = put(ModItems.neutron_ingot, scale(neutronNugget, 9));
        put(ModBlocks.neutron, scale(neutronIngot, 9));
        put(ATItems.NEUTRON_PLATE, neutronIngot);
        add(ModItems.neutron_gear, a(MACHINA, 48), a(METALLUM, 72), a(COSMOS, 96), a(ORDO, 24));
        var infinityNugget = add(ModItems.infinity_nugget, a(INFINITAS, 9), a(METALLUM, 6), a(COSMOS, 5),
                a(ORDO, 3));
        var infinityIngot = put(ModItems.infinity_ingot, scale(infinityNugget, 9));
        put(ModBlocks.infinity, scale(infinityIngot, 9));
        put(ATItems.INFINITY_PLATE, infinityIngot);
        gauntletParts(crystalMatrixIngot, ATItems.FOCUS_SETTING_CRYSTAL_MATRIX, ATItems.FINGER_CAPS_CRYSTAL_MATRIX,
                ATItems.MAGIC_CIRCUIT_INLAY_CRYSTAL_MATRIX);
        gauntletParts(neutronIngot, ATItems.FOCUS_SETTING_NEUTRONIUM, ATItems.FINGER_CAPS_NEUTRONIUM,
                ATItems.MAGIC_CIRCUIT_INLAY_NEUTRONIUM);
        gauntletParts(infinityIngot, ATItems.FOCUS_SETTING_INFINITY, ATItems.FINGER_CAPS_INFINITY,
                ATItems.MAGIC_CIRCUIT_INLAY_INFINITY);
        var refinedCoal = add(ModItems.refined_coal, a(POTENTIA, 40), a(IGNIS, 36), a(COSMOS, 4));
        put(ModBlocks.refined_coal_block, scale(refinedCoal, 9));
        var starFuel = add(ModItems.star_fuel, a(POTENTIA, 54), a(IGNIS, 54), a(COSMOS, 48), a(SPATIOTEMPUS, 12));
        put(ModBlocks.star_fuel_block, scale(starFuel, 9));
        add(ModItems.record_fragment, a(SENSUS, 8), a(COGNITIO, 4), a(COSMOS, 1));
        add(ModItems.forge_energy, a(POTENTIA, 1));
        add(ModItems.cosmic_meatballs, a(VICTUS, 72), a(BESTIA, 64), a(COSMOS, 12));
        add(ModItems.ultimate_stew, a(VICTUS, 80), a(HERBA, 72), a(AQUA, 24));
        add(ModBlocks.endless_cake, a(VICTUS, 96), a(HERBA, 40), a(DESIDERIUM, 28), a(INFINITAS, 16));
        add(ModItems.matter_cluster, a(VACUOS, 16), a(SPATIOTEMPUS, 8));
        add(ModItems.full_matter_cluster, a(VACUOS, 64), a(SPATIOTEMPUS, 48), a(TERRA, 32));
        add(ModItems.singularity, a(SPATIOTEMPUS, 48), a(VACUOS, 32), a(ORDO, 16), a(TERMINUS, 8));
        add(ModItems.eternal_singularity, a(SPATIOTEMPUS, 192), a(COSMOS, 128), a(VACUOS, 96), a(ORDO, 80),
                a(TERMINUS, 64));
        add(ModItems.endest_pearl, a(ALIENIS, 80), a(SPATIOTEMPUS, 64), a(VACUOS, 40), a(COSMOS, 32),
                a(TERMINUS, 32));
        add(ModItems.infinity_catalyst, a(ALKIMIA, 64), a(PERMUTATIO, 56), a(COSMOS, 48), a(ORDO, 40),
                a(SPATIOTEMPUS, 24), a(INFINITAS, 24));
    }

    private void gauntletParts(AspectList material, ItemLike setting, ItemLike fingers, ItemLike inlay) {
        put(setting, material.add(aspects.getOrThrow(VINCULUM), 16));
        put(fingers, material.add(aspects.getOrThrow(MOTUS), 16));
        put(inlay, material.add(aspects.getOrThrow(PRAECANTATIO), 16));
    }

    private void machines() {
        var compressedCraftingTable = add(ModBlocks.compressed_crafting_table, a(FABRICO, 180));
        put(ModBlocks.double_compressed_crafting_table, scale(compressedCraftingTable, 9));
        add(ModBlocks.sculk_crafting_table, a(FABRICO, 192), a(SENSUS, 64), a(MORTUUS, 48), a(TENEBRAE, 24));
        add(ModBlocks.nether_crafting_table, a(FABRICO, 224), a(IGNIS, 80), a(METALLUM, 48), a(MORTUUS, 40),
                a(PRAECANTATIO, 24));
        add(ModBlocks.end_crafting_table, a(FABRICO, 256), a(ALIENIS, 96), a(SPATIOTEMPUS, 64), a(VACUOS, 48),
                a(VITREUS, 32));
        add(ModBlocks.extreme_crafting_table, a(FABRICO, 384), a(ORDO, 160), a(VITREUS, 128), a(PRAECANTATIO, 96),
                a(SPATIOTEMPUS, 80), a(COSMOS, 48));
        add(ModBlocks.extreme_smithing_table, a(FABRICO, 320), a(METALLUM, 240), a(INSTRUMENTUM, 160), a(ORDO, 96),
                a(COSMOS, 80), a(INFINITAS, 24));
        add(ModBlocks.extreme_anvil, a(METALLUM, 320), a(FABRICO, 240), a(INSTRUMENTUM, 128), a(ORDO, 64),
                a(COSMOS, 64));
        add(ModBlocks.compressed_chest, a(VACUOS, 96), a(HERBA, 80), a(MACHINA, 24), a(SPATIOTEMPUS, 16));
        add(ModBlocks.infinity_chest, a(VACUOS, 320), a(SPATIOTEMPUS, 192), a(INFINITAS, 80), a(MACHINA, 64),
                a(VINCULUM, 48));
        add(ModBlocks.tesseract, a(SPATIOTEMPUS, 192), a(VINCULUM, 128), a(MOTUS, 96), a(MACHINA, 80),
                a(VACUOS, 64));
        add(ModBlocks.soul_farmland, a(TERRA, 48), a(HERBA, 40), a(SPIRITUS, 32), a(VICTUS, 24));
        add(ModItems.side_config_card, a(COGNITIO, 24), a(ORDO, 20), a(MACHINA, 16), a(METALLUM, 12));
        add(ModItems.enhancement_core, a(POTENTIA, 128), a(PRAECANTATIO, 96), a(VITREUS, 80), a(COSMOS, 64),
                a(INFINITAS, 16));
        add(ModItems.upgrade_smithing_template, a(FABRICO, 128), a(ORDO, 96), a(INSTRUMENTUM, 64), a(METALLUM, 48),
                a(INFINITAS, 20));
        add(ModItems.infinity_upgrade, a(MACHINA, 192), a(POTENTIA, 160), a(COSMOS, 128), a(SPATIOTEMPUS, 96),
                a(INFINITAS, 24));
        add(ModBlocks.neutron_collector, a(MACHINA, 64), a(METALLUM, 48), a(POTENTIA, 32), a(VITREUS, 24),
                a(COSMOS, 16));
        add(ModBlocks.dense_neutron_collector, a(MACHINA, 128), a(METALLUM, 96), a(POTENTIA, 64), a(VITREUS, 48),
                a(COSMOS, 48));
        add(ModBlocks.denser_neutron_collector, a(MACHINA, 224), a(METALLUM, 160), a(POTENTIA, 112), a(VITREUS, 80),
                a(COSMOS, 112));
        add(ModBlocks.densest_neutron_collector, a(MACHINA, 384), a(METALLUM, 256), a(POTENTIA, 192),
                a(VITREUS, 128), a(COSMOS, 256));
        add(ModBlocks.neutron_compressor, a(MACHINA, 80), a(METALLUM, 64), a(SPATIOTEMPUS, 48), a(VACUOS, 32),
                a(COSMOS, 24));
        add(ModBlocks.dense_neutron_compressor, a(MACHINA, 144), a(METALLUM, 112), a(SPATIOTEMPUS, 96),
                a(VACUOS, 64), a(COSMOS, 48));
        add(ModBlocks.denser_neutron_compressor, a(MACHINA, 240), a(METALLUM, 192), a(SPATIOTEMPUS, 192),
                a(VACUOS, 112), a(COSMOS, 96));
        add(ModBlocks.densest_neutron_compressor, a(MACHINA, 400), a(METALLUM, 320), a(SPATIOTEMPUS, 384),
                a(VACUOS, 192), a(COSMOS, 160));
    }

    private void tools() {
        add(ModItems.blaze_sword, a(AVERSIO, 92), a(IGNIS, 80), a(MORTUUS, 32), a(POTENTIA, 24));
        add(ModItems.blaze_bow, a(AVERSIO, 48), a(IGNIS, 64), a(VOLATUS, 32), a(POTENTIA, 24));
        add(ModItems.blaze_pickaxe, a(INSTRUMENTUM, 48), a(IGNIS, 72), a(TERRA, 40), a(METALLUM, 24));
        add(ModItems.blaze_shovel, a(INSTRUMENTUM, 32), a(IGNIS, 48), a(TERRA, 24), a(PERMUTATIO, 36));
        add(ModItems.blaze_axe, a(INSTRUMENTUM, 48), a(IGNIS, 64), a(HERBA, 40), a(AVERSIO, 24));
        add(ModItems.blaze_hoe, a(INSTRUMENTUM, 40), a(IGNIS, 48), a(HERBA, 40), a(TERRA, 32), a(SPIRITUS, 24));
        add(ModItems.crystal_sword, a(AVERSIO, 192), a(VITREUS, 112), a(ORDO, 64), a(PRAECANTATIO, 48),
                a(COSMOS, 24));
        add(ModItems.crystal_bow, a(AVERSIO, 96), a(VITREUS, 96), a(VOLATUS, 64), a(POTENTIA, 48), a(COSMOS, 24));
        add(ModItems.crystal_pickaxe, a(INSTRUMENTUM, 96), a(VITREUS, 128), a(TERRA, 72), a(DESIDERIUM, 64),
                a(PRAECANTATIO, 48), a(COSMOS, 32));
        add(ModItems.crystal_shovel, a(INSTRUMENTUM, 72), a(VITREUS, 80), a(TERRA, 56), a(MOTUS, 48), a(COSMOS, 16));
        add(ModItems.crystal_axe, a(INSTRUMENTUM, 96), a(VITREUS, 112), a(HERBA, 72), a(AVERSIO, 48), a(COSMOS, 32));
        add(ModItems.crystal_hoe, a(INSTRUMENTUM, 80), a(VITREUS, 96), a(HERBA, 72), a(TERRA, 56), a(ORDO, 40),
                a(COSMOS, 24));
        add(ModItems.neutron_horse_armor, a(PRAEMUNIO, 96), a(METALLUM, 80), a(COSMOS, 72), a(BESTIA, 48));
        add(ModItems.neutron_wolf_armor, a(PRAEMUNIO, 112), a(BESTIA, 56), a(COSMOS, 48), a(MOTUS, 40), a(GELUM, 24));
        add(ModItems.neutron_ring, a(SPATIOTEMPUS, 160), a(VACUOS, 96), a(VINCULUM, 64), a(COSMOS, 56),
                a(METALLUM, 32));
    }

    private void infinityEquipment() {
        add(ModItems.infinity_sword, a(AVERSIO, 392), a(TERMINUS, 256), a(COSMOS, 160), a(INFINITAS, 128),
                a(PERDITIO, 96));
        add(ModItems.infinity_bow, a(AVERSIO, 192), a(VOLATUS, 128), a(SENSUS, 112), a(COSMOS, 96),
                a(INFINITAS, 80));
        add(ModItems.infinity_crossbow, a(AVERSIO, 224), a(VOLATUS, 112), a(IGNIS, 96), a(COSMOS, 96),
                a(INFINITAS, 96));
        add(ModItems.infinity_trident, a(AVERSIO, 192), a(AQUA, 160), a(MOTUS, 112), a(VINCULUM, 64), a(COSMOS, 64),
                a(INFINITAS, 56));
        add(ModItems.infinity_mace, a(AVERSIO, 144), a(TERRA, 96), a(MOTUS, 80), a(POTENTIA, 64), a(COSMOS, 32),
                a(INFINITAS, 12));
        add(ModItems.infinity_shield, a(PRAEMUNIO, 384), a(TERRA, 128), a(METALLUM, 112), a(COSMOS, 96),
                a(INFINITAS, 96));
        add(ModItems.infinity_pickaxe, a(INSTRUMENTUM, 224), a(TERRA, 192), a(PERDITIO, 144), a(DESIDERIUM, 96),
                a(COSMOS, 128), a(INFINITAS, 128));
        add(ModItems.infinity_shovel, a(INSTRUMENTUM, 192), a(TERRA, 144), a(PERDITIO, 128), a(SPATIOTEMPUS, 80),
                a(TERMINUS, 48), a(COSMOS, 96), a(INFINITAS, 104));
        add(ModItems.infinity_axe, a(INSTRUMENTUM, 208), a(HERBA, 192), a(PERDITIO, 144), a(AVERSIO, 96),
                a(COSMOS, 112), a(INFINITAS, 112));
        add(ModItems.infinity_hoe, a(INSTRUMENTUM, 192), a(HERBA, 224), a(VICTUS, 160), a(TERRA, 128),
                a(COSMOS, 96), a(INFINITAS, 104));
        add(ModItems.infinity_helmet, a(PRAEMUNIO, 256), a(SENSUS, 160), a(AER, 80), a(COSMOS, 128),
                a(INFINITAS, 152));
        add(ModItems.infinity_chestplate, a(PRAEMUNIO, 384), a(VOLATUS, 192), a(VICTUS, 128), a(COSMOS, 192),
                a(INFINITAS, 192));
        add(ModItems.infinity_pants, a(PRAEMUNIO, 288), a(METALLUM, 192), a(ORDO, 128), a(COSMOS, 160),
                a(INFINITAS, 128));
        add(ModItems.infinity_boots, a(PRAEMUNIO, 192), a(MOTUS, 192), a(AER, 96), a(COSMOS, 96), a(INFINITAS, 80));
        add(ModItems.infinity_elytra, a(VOLATUS, 320), a(AER, 160), a(MOTUS, 128), a(COSMOS, 112), a(INFINITAS, 96));
        add(ModItems.infinity_bucket, a(VACUOS, 256), a(AQUA, 192), a(SPATIOTEMPUS, 128), a(INSTRUMENTUM, 96),
                a(INFINITAS, 64));
        add(ModItems.infinity_totem, a(VICTUS, 192), a(SPIRITUS, 128), a(PRAEMUNIO, 96), a(MORTUUS, 64),
                a(INFINITAS, 32));
        add(ModItems.infinity_clock, a(SPATIOTEMPUS, 384), a(MACHINA, 144), a(MOTUS, 96), a(ORDO, 80),
                a(INFINITAS, 64));
        add(ModItems.infinity_umbrella, a(AER, 192), a(AQUA, 128), a(POTENTIA, 96), a(LUX, 64), a(ORDO, 64),
                a(INFINITAS, 80));
        add(ModItems.infinity_ring, a(SPATIOTEMPUS, 320), a(VACUOS, 192), a(ALIENIS, 160), a(COSMOS, 160),
                a(INFINITAS, 192), a(VINCULUM, 96));
    }

    private void arcaneMaterials() {
        add(ATItems.ERUDITE_MATRIX, a(COGNITIO, 256), a(ORDO, 128), a(MACHINA, 64), a(INFINITAS, 24));
        add(ATItems.DEVOURER_CHEST, a(VACUOS, 160), a(DESIDERIUM, 96), a(MOTUS, 64), a(SPATIOTEMPUS, 48), a(TERMINUS, 16));
        add(ATItems.OMNISEAL, a(MACHINA, 128), a(COGNITIO, 80), a(MOTUS, 64), a(ORDO, 48), a(INFINITAS, 24));
        add(ATItems.MYRIAD_THAUMATORIUM, a(ALKIMIA, 224), a(MACHINA, 160), a(COSMOS, 128), a(INFINITAS, 24));
        add(ATItems.NINE_REALMS_FURNACE, a(IGNIS, 432), a(METALLUM, 320), a(POTENTIA, 192), a(MACHINA, 128), a(TERMINUS, 64));
        add(ATItems.INFINITUS_CRYSTAL, a(INFINITAS, 15), a(VITREUS, 10));
        add(ATItems.EXTREMELY_PRIMORDIAL_PEARL, a(AER, 80), a(IGNIS, 80), a(AQUA, 80), a(TERRA, 80), a(ORDO, 80),
                a(PERDITIO, 80), a(AURAM, 128));
        var primordialStone = add(ATItems.PRIMORDIAL_STONE, a(TERRA, 32), a(PRAECANTATIO, 24), a(ORDO, 16),
                a(AURAM, 8));
        put(ATItems.PRIMORDIAL_INFUSION_PILLAR, scale(primordialStone, 2));
        add(ATItems.LIMIT_FRAME, a(METALLUM, 240), a(TERRA, 192), a(PRAEMUNIO, 160), a(COSMOS, 96), a(MACHINA, 64));
        add(ATItems.LIMIT_ALCHEMICAL_CONSTRUCT, a(ALKIMIA, 112), a(MACHINA, 80), a(METALLUM, 72), a(COSMOS, 64),
                a(VITREUS, 48), a(INFINITAS, 12));
        add(ATItems.INTER_CRYSTAL_MATRIX_WAND_CAP, a(VITREUS, 128), a(METALLUM, 80), a(ORDO, 64),
                a(INSTRUMENTUM, 48));
        add(ATItems.CRYSTAL_MATRIX_WAND_CAP, a(PRAECANTATIO, 160), a(POTENTIA, 144), a(VITREUS, 128), a(ORDO, 96),
                a(AURAM, 64), a(INFINITAS, 8));
        add(ATItems.INFINITY_WAND_CAP, a(PRAECANTATIO, 240), a(INFINITAS, 128), a(ORDO, 112), a(METALLUM, 96),
                a(COSMOS, 88), a(SPATIOTEMPUS, 64));
        add(ATItems.NEUTRONIUM_WAND_ROD, a(POTENTIA, 320), a(COSMOS, 240), a(METALLUM, 160), a(PRAECANTATIO, 144),
                a(AURAM, 96), a(INFINITAS, 48));
        add(ATItems.ARCANE_SINGULARITY_FOCUS, a(PRAECANTATIO, 224), a(SPATIOTEMPUS, 160), a(VACUOS, 128),
                a(COSMOS, 96), a(POTENTIA, 80));
    }

    private void relics() {
        add(ATItems.SIBYL_LEAF, a(HERBA, 128), a(AURAM, 96), a(LUX, 64), a(COGNITIO, 48), a(INFINITAS, 16));
        add(ATItems.INFINITY_SCRIBING_TOOLS, a(COGNITIO, 192), a(SENSUS, 96), a(PERMUTATIO, 80), a(AQUA, 48),
                a(INFINITAS, 28));
        add(ATItems.AKASHIC_RECORDS, a(COGNITIO, 384), a(SPIRITUS, 128), a(SENSUS, 96), a(SPATIOTEMPUS, 96),
                a(COSMOS, 64), a(PRAECANTATIO, 64));
        add(ATItems.PULVIS_PHILOSOPHORUM, a(ALKIMIA, 192), a(PERMUTATIO, 160), a(ORDO, 96), a(AURAM, 80),
                a(DESIDERIUM, 64));
        add(ATItems.CAUSALITY_COLLAPSER_PEARL, a(TERMINUS, 192), a(VACUOS, 160), a(PERDITIO, 128),
                a(SPATIOTEMPUS, 112), a(ALIENIS, 80), a(COSMOS, 64));
        add(ATItems.AEGIS_GIRDLE, a(PRAEMUNIO, 400), a(POTENTIA, 160), a(VICTUS, 96), a(ORDO, 64), a(INFINITAS, 64));
        add(ATItems.LETHE_WATER, a(AQUA, 96), a(COGNITIO, 80), a(VACUOS, 64), a(ORDO, 32), a(TERMINUS, 8));
        add(ATItems.HALAHALA_URN, a(ALKIMIA, 192), a(VITIUM, 160), a(VACUOS, 128), a(PERMUTATIO, 96),
                a(TERMINUS, 24), a(INFINITAS, 32));
    }

    private void arcaneMachines() {
        add(ATItems.NEUTRONIUM_CRUCIBLE, a(ALKIMIA, 224), a(METALLUM, 192), a(COSMOS, 160), a(AQUA, 128),
                a(IGNIS, 96), a(VINCULUM, 64));
        add(ATItems.NEUTRONIUM_ALEMBIC, a(ALKIMIA, 192), a(VACUOS, 192), a(COSMOS, 144), a(SPATIOTEMPUS, 112),
                a(VITREUS, 96), a(VINCULUM, 64));
        add(ATItems.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY, a(ALKIMIA, 256), a(COSMOS, 192), a(IGNIS, 160),
                a(MACHINA, 144), a(VACUOS, 96), a(INFINITAS, 16), a(TERMINUS, 32));
        add(ATItems.LIMIT_MATRIX, a(ORDO, 256), a(PRAECANTATIO, 192), a(VINCULUM, 128), a(SPATIOTEMPUS, 96),
                a(AURAM, 80), a(VITREUS, 64));
        add(ATItems.INFINITY_CHARGER, a(AURAM, 192), a(POTENTIA, 160), a(MACHINA, 112), a(PRAECANTATIO, 96),
                a(INFINITAS, 24));
        add(ATItems.NODE_ANCHOR, a(VINCULUM, 224), a(AURAM, 192), a(SPATIOTEMPUS, 160), a(ORDO, 128), a(COSMOS, 64),
                a(INFINITAS, 16));
        add(ATItems.INFINITUS_COLLECTOR, a(MACHINA, 80), a(AURAM, 64), a(ALKIMIA, 48), a(ORDO, 32),
                a(SPATIOTEMPUS, 16));
        add(ATItems.INFINITUS_COLLECTOR_COMPACT, a(MACHINA, 144), a(AURAM, 112), a(ALKIMIA, 80),
                a(SPATIOTEMPUS, 48), a(VINCULUM, 32), a(INFINITAS, 12));
        add(ATItems.INFINITUS_COLLECTOR_DENSE, a(MACHINA, 240), a(AURAM, 192), a(ALKIMIA, 128), a(SPATIOTEMPUS, 96),
                a(VINCULUM, 64), a(INFINITAS, 32));
        add(ATItems.INFINITUS_COLLECTOR_ENDLESS, a(MACHINA, 384), a(INFINITAS, 192), a(COSMOS, 160),
                a(SPATIOTEMPUS, 144), a(ALKIMIA, 128), a(LUX, 96));
        add(ATItems.CRYSTAL_MATRIX_JAR, a(VACUOS, 32), a(ALKIMIA, 16), a(VITREUS, 24));
        add(ATItems.NEUTRONIUM_JAR, a(VACUOS, 64), a(ALKIMIA, 32), a(COSMOS, 16));
        add(ATItems.INFINITY_JAR, a(VACUOS, 128), a(ALKIMIA, 64), a(INFINITAS, 32));
        add(ATItems.ORIGIN_JAR, a(INFINITAS, 256), a(VACUOS, 240), a(ALKIMIA, 192), a(PRAECANTATIO, 160),
                a(AURAM, 128), a(COSMOS, 96));
        add(ATItems.IRIDESCENT_WHITE_HOLE, a(COSMOS, 320), a(SPATIOTEMPUS, 256), a(LUX, 224), a(INFINITAS, 192),
                a(MOTUS, 160));
    }

    private void creativeJar() {
        add(TTItems.JAR_CREATIVE, a(VITREUS, 2), a(HERBA, 1), a(PRAECANTATIO, 31), a(AER, 30), a(IGNIS, 30),
                a(AQUA, 30), a(TERRA, 30), a(ORDO, 30), a(PERDITIO, 30), a(POTENTIA, 15), a(AURAM, 12),
                a(VACUOS, 12), a(ALIENIS, 12));
    }

    private AspectInstance a(ResourceKey<IAspect> key, int amount) {
        return new AspectInstance(aspects.getOrThrow(key), amount);
    }

    private AspectList add(ItemLike item, AspectInstance... entries) {
        return put(item, AspectList.of(entries));
    }

    private AspectList put(ItemLike item, AspectList list) {
        items.add(BuiltInRegistries.ITEM.wrapAsHolder(item.asItem()), list, false);
        return list;
    }

    private static AspectList scale(AspectList list, int factor) {
        return AspectList.ofEntries(list.entries().stream()
                .map(entry -> entry.withAmount(entry.amount() * factor)).toList());
    }
}
