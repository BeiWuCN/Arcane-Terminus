package com.beiwu.arcaneterminus.data.lang;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.compat.jade.JadeOption;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATEntities;
import com.beiwu.arcaneterminus.registry.ATItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;
import org.jspecify.annotations.NonNull;

public final class EnUsProvider extends LanguageProvider {
    public EnUsProvider(PackOutput output) {
        super(output, ArcaneTerminus.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("death.attack.true_damage", "%1$s was annihilated");
        add("death.attack.true_damage.player", "%1$s was annihilated by %2$s");
        add("advancement.arcane_terminus.crystal_matrix_gauntlet", "In a Snap");
        add("advancement.arcane_terminus.neutronium_gauntlet", "Light Work");
        add("advancement.arcane_terminus.infinity_gauntlet", "As Quick as Thought");
        add("advancement.arcane_terminus.sibyl_leaf", "Sugar Cane, You're Free!");
        add("advancement.arcane_terminus.aegis_girdle", "Divine Protection");
        add("advancement.arcane_terminus.crystal_matrix_plate", "A Thin Slice");
        add("advancement.arcane_terminus.neutron_plate", "Hammer It Home");
        add("advancement.arcane_terminus.infinity_plate", "Infinity, Flattened");
        add("advancement.arcane_terminus.crystal_matrix_gauntlet.desc", "Obtain a Crystal Matrix Gauntlet");
        add("advancement.arcane_terminus.neutronium_gauntlet.desc", "Obtain a Cosmic Neutronium Gauntlet");
        add("advancement.arcane_terminus.infinity_gauntlet.desc", "Obtain an Infinity Gauntlet");
        add("advancement.arcane_terminus.sibyl_leaf.desc", "Obtain Sibyl's Leaf");
        add("advancement.arcane_terminus.aegis_girdle.desc", "Obtain Aegis's Blessing");
        add("advancement.arcane_terminus.crystal_matrix_plate.desc", "Obtain a Crystal Matrix Plate");
        add("advancement.arcane_terminus.neutron_plate.desc", "Obtain a Neutronium Plate");
        add("advancement.arcane_terminus.infinity_plate.desc", "Obtain an Infinity Plate");
        add("advancement.arcane_terminus.akashic_record", "Arcane Terminus");
        add("advancement.arcane_terminus.akashic_record.desc", "Obtain the Akashic Records to open the first page of Arcane Terminus");
        add("advancement.arcane_terminus.writing", "Stationery for Life");
        add("advancement.arcane_terminus.writing.desc", "Carry both a Sibyl's Leaf and the Qalam and Everlasting Ink");
        add("advancement.arcane_terminus.lethe_water", "What Did I Drink?");
        add("advancement.arcane_terminus.lethe_water.desc", "Drink the Water of Lethe");
        add("advancement.arcane_terminus.extremely_primordial_pearl", "All Paths Return to One");
        add("advancement.arcane_terminus.extremely_primordial_pearl.desc", "Obtain an Extremely Primordial Pearl");
        add("advancement.arcane_terminus.primordial_stone", "Two Pillars Down");
        add("advancement.arcane_terminus.primordial_stone.desc", "Obtain Primordial Stone for an infusion altar");
        add("advancement.arcane_terminus.pulvis_philosophorum", "A Pinch Will Do");
        add("advancement.arcane_terminus.pulvis_philosophorum.desc", "Obtain some reusable Pulvis Philosophorum");
        add("advancement.arcane_terminus.limit_matrix", "A Sure Thing");
        add("advancement.arcane_terminus.limit_matrix.desc", "Obtain a Transfinite Matrix");
        add("advancement.arcane_terminus.limit_infusion_altar", "Four Pillars");
        add("advancement.arcane_terminus.limit_infusion_altar.desc", "Form a Transfinite Infusion Altar using Pulvis Philosophorum on a Transfinite Matrix");
        add("advancement.arcane_terminus.origin_jar", "Straight from the Source");
        add("advancement.arcane_terminus.origin_jar.desc", "Obtain an Origin Jar");
        add("advancement.arcane_terminus.release", "Who Pulled the Plug?");
        add("advancement.arcane_terminus.release.desc", "Sneak and use a wand to release an Iridescent White Hole from an Origin Jar");
        add("advancement.arcane_terminus.spyglass_white_hole", "Is It the Sun?");
        add("advancement.arcane_terminus.spyglass_white_hole.desc", "Look at an Iridescent White Hole through a spyglass");
        add("advancement.arcane_terminus.halahala_urn", "Stirring the Milk Ocean");
        add("advancement.arcane_terminus.halahala_urn.desc", "Place an Urn of the Poison Sea");
        add("advancement.arcane_terminus.restore_aura", "Clear the Air");
        add("advancement.arcane_terminus.restore_aura.desc", "Use Pulvis Philosophorum on an Urn of the Poison Sea containing flux and no Void Seed to restore aura");
        add("advancement.arcane_terminus.neutronium_crucible", "Who's Boiling Water?");
        add("advancement.arcane_terminus.neutronium_crucible.desc", "Place the Never-Dry Crucible");
        add("advancement.arcane_terminus.myriad_thaumatorium", "In an Instant");
        add("advancement.arcane_terminus.myriad_thaumatorium.desc", "Use Pulvis Philosophorum to form a Myriad Thaumatorium atop the Never-Dry Crucible");
        add("advancement.arcane_terminus.erudite_matrix", "Total Recall");
        add("advancement.arcane_terminus.erudite_matrix.desc", "Place an Erudite Matrix to expand a thaumatorium’s memory");
        add("advancement.arcane_terminus.crystal_matrix_jar", "A Roomier Jar");
        add("advancement.arcane_terminus.crystal_matrix_jar.desc", "Place a Crystal Matrix Essentia Jar");
        add("advancement.arcane_terminus.neutronium_jar", "Three Jars to Spare");
        add("advancement.arcane_terminus.neutronium_jar.desc", "Place a Neutronium Essentia Jar");
        add("advancement.arcane_terminus.infinity_jar", "Bottle the Ocean");
        add("advancement.arcane_terminus.infinity_jar.desc", "Place an Infinity Essentia Jar");
        add("advancement.arcane_terminus.cosmic_neutronium_essentia_smeltery", "Every Last Drop");
        add("advancement.arcane_terminus.cosmic_neutronium_essentia_smeltery.desc", "Place a Cosmic Neutronium Essentia Smeltery");
        add("advancement.arcane_terminus.neutronium_alembic", "Stars in the Well");
        add("advancement.arcane_terminus.neutronium_alembic.desc", "Place a Stellar Well Alembic");
        add("advancement.arcane_terminus.nine_realms_furnace", "Light It and Stand Back");
        add("advancement.arcane_terminus.nine_realms_furnace.desc", "Ignite the red supergiant in a Furnace of the Nine Realms with Pulvis Philosophorum");
        add("advancement.arcane_terminus.causality_collapser_pearl", "Handle with Care");
        add("advancement.arcane_terminus.causality_collapser_pearl.desc", "Obtain a Causality Collapser Pearl");
        add("advancement.arcane_terminus.rift_impact", "Right in the Rift");
        add("advancement.arcane_terminus.rift_impact.desc", "Hit a Flux Rift directly with a Paradox Pearl");
        add("advancement.arcane_terminus.rebound", "Return to Sender");
        add("advancement.arcane_terminus.rebound.desc", "Have an Iridescent White Hole deflect your Paradox Pearl");
        add("advancement.arcane_terminus.collapse", "Lights Out");
        add("advancement.arcane_terminus.collapse.desc", "Throw a Causality Collapser Pearl through the furnace mouth and hit the red supergiant to collapse it");
        add("advancement.arcane_terminus.spyglass_black_hole", "Is It an Eclipse?");
        add("advancement.arcane_terminus.spyglass_black_hole.desc", "Look at a Paradox Black Hole through a spyglass");
        add("advancement.arcane_terminus.infinitus_collector", "Growing Crystals");
        add("advancement.arcane_terminus.infinitus_collector.desc", "Place an Infinitus Collector");
        add("advancement.arcane_terminus.infinitus_crystal", "A Sliver of Infinity");
        add("advancement.arcane_terminus.infinitus_crystal.desc", "Obtain an Infinitus Crystal");
        add("advancement.arcane_terminus.infinitus_collector_compact", "Borrowing from the Neighbours");
        add("advancement.arcane_terminus.infinitus_collector_compact.desc", "Place a Dense Infinitus Collector that draws aspects from aura nodes");
        add("advancement.arcane_terminus.infinitus_collector_dense", "Ten for One");
        add("advancement.arcane_terminus.infinitus_collector_dense.desc", "Place a Denser Infinitus Collector");
        add("advancement.arcane_terminus.infinitus_collector_endless", "Just a Sample");
        add("advancement.arcane_terminus.infinitus_collector_endless.desc", "Place a Densest Infinitus Collector that only needs a node as a pattern");
        add("advancement.arcane_terminus.node_anchor", "I’ll Be Right Back");
        add("advancement.arcane_terminus.node_anchor.desc", "Place a Node Anchor");
        add("advancement.arcane_terminus.infinity_charger", "A Spring in Return");
        add("advancement.arcane_terminus.infinity_charger.desc", "Place a Gushing Charger");
        add("advancement.arcane_terminus.construction", "Under Construction");
        add("advancement.arcane_terminus.construction.desc", "Obtain a Limit Frame and a Limit Alchemical Construct");
        add("advancement.arcane_terminus.crystal_matrix_neutronium_wand", "Handheld Star");
        add("advancement.arcane_terminus.crystal_matrix_neutronium_wand.desc", "Obtain a wand fitted with Charged Crystal Matrix Caps and a Cosmic Neutronium Wand Rod");
        add("advancement.arcane_terminus.crystal_matrix_wand_cap", "Six Channels");
        add("advancement.arcane_terminus.crystal_matrix_wand_cap.desc", "Obtain a Charged Crystal Matrix Cap");
        add("advancement.arcane_terminus.neutronium_wand_rod", "Heavy Lifting");
        add("advancement.arcane_terminus.neutronium_wand_rod.desc", "Obtain a Cosmic Neutronium Wand Rod");
        add("advancement.arcane_terminus.infinity_wand_cap", "A Hundredth of the Cost");
        add("advancement.arcane_terminus.infinity_wand_cap.desc", "Obtain an Infinity Wand Cap");
        add("advancement.arcane_terminus.infinity_neutronium_wand", "No More Recharging");
        add("advancement.arcane_terminus.infinity_neutronium_wand.desc", "Obtain a wand fitted with Infinity Caps and a Cosmic Neutronium Wand Rod");
        add("advancement.arcane_terminus.arcane_singularity_focus", "One More Glyph");
        add("advancement.arcane_terminus.arcane_singularity_focus.desc", "Obtain an Arcane Singularity Focus");
        add("advancement.arcane_terminus.omniseal", "Odd Jobs");
        add("advancement.arcane_terminus.omniseal.desc", "Obtain an Omniseal with eleven different jobs");
        add("advancement.arcane_terminus.blaze_cube_golem", "Furnace Hand");
        add("advancement.arcane_terminus.blaze_cube_golem.desc", "Obtain a Blazing Cube Golem");
        add("advancement.arcane_terminus.crystal_matrix_golem", "Sharp Eyes, Nimble Fingers");
        add("advancement.arcane_terminus.crystal_matrix_golem.desc", "Obtain a Crystal Matrix Golem");
        add("advancement.arcane_terminus.neutron_golem", "Small but Mighty");
        add("advancement.arcane_terminus.neutron_golem.desc", "Obtain a Neutronium Golem");
        add("advancement.arcane_terminus.infinity_golem", "Cleared for Takeoff");
        add("advancement.arcane_terminus.infinity_golem.desc", "Obtain an Infinity Golem");
        add("advancement.arcane_terminus.spyglass_infinity_golem", "IM SUPERGOLEM!");
        add("advancement.arcane_terminus.spyglass_infinity_golem.desc", "Look at an Infinity Golem through a spyglass");
        add("advancement.arcane_terminus.devourer_chest", "Does It Bite?");
        add("advancement.arcane_terminus.devourer_chest.desc", "Place a Devourer's Chest");

        add("gui.arcane_terminus.search_formula", "Output or recipe ID");
        add("tooltip.arcane_terminus.crystal_matrix_jar", "A little room to spare");
        add("tooltip.arcane_terminus.neutronium_jar", "Four jars in one");
        add("tooltip.arcane_terminus.infinity_jar", "An ocean in a jar");
        add("tooltip.arcane_terminus.crystal_matrix_plate", "Paper-thin");
        add("tooltip.arcane_terminus.primordial_stone", "Two stones to a pillar");
        add("tooltip.arcane_terminus.limit_matrix", "Steady as a rock");
        add("tooltip.arcane_terminus.iridescent_white_hole", "Filled to overflowing");
        add("tooltip.arcane_terminus.omniseal.effect", "Use in air to cycle jobs. Sneak to cycle back.");
        add("tooltip.arcane_terminus.omniseal", "All-knowing, all-capable");
        add("tooltip.arcane_terminus.erudite_matrix", "An encyclopaedic memory");
        add("tooltip.arcane_terminus.devourer_chest", "Keep your hands clear");
        add("tooltip.arcane_terminus.nine_realms_furnace", "Nine realms for a furnace, stars for fuel.");
        add("tooltip.arcane_terminus.myriad_thaumatorium", "The flame burns pure blue.");
        add("gui.arcane_terminus.devourer_chest.range", "Collection area: %s×%s×%s (left-click to expand)");
        add("gui.arcane_terminus.devourer_chest.off", "Automatic collection and sorting: Off");
        add("gui.arcane_terminus.devourer_chest.on", "Automatic collection and sorting: On");
        add("message.arcane_terminus.devourer_chest.off", "Devourer's Chest deactivated");
        add("message.arcane_terminus.devourer_chest.on", "Devourer's Chest activated");
        add("block.arcane_terminus.devourer_chest", "Devourer's Chest");
        add("block.arcane_terminus.erudite_matrix", "Erudite Matrix");
        add("block.arcane_terminus.nine_realms_furnace", "Furnace of the Nine Realms");
        add("block.arcane_terminus.myriad_thaumatorium", "Myriad Thaumatorium");
        add("block.arcane_terminus.myriad_thaumatorium_top", "Myriad Thaumatorium");
        add("item.arcane_terminus.crystal_matrix_gauntlet.flavor", "A flick of the fingers");
        add("item.arcane_terminus.neutronium_gauntlet.flavor", "A heavy hand");
        add("item.arcane_terminus.infinity_gauntlet.flavor", "At will");
        add("item.arcane_terminus.omniseal", "Omniseal");
        add("golem.material.arcane_terminus.blaze_cube", "Blazing Cube");
        add("research.arcane_terminus.crystal_matrix_jar.notes",
                "I measured the inside of the rim of a Warded Jar. Two Crystal Matrix Plates should be just enough to make a new seal.");
        add("research.arcane_terminus.crystal_matrix_jar.stage_0",
                "I emptied several jars into the Crystal Matrix Essentia Jar before the level reached the halfway mark.<BR>It holds 4,000 units of one kind of essentia. The Warded Jar must be empty before infusion.");
        add("research.arcane_terminus.neutronium_jar.notes",
                "The Crystal Matrix Essentia Jars served me well until I tried to drain the smeltery. Where am I to put another row of jars?");
        add("research.arcane_terminus.neutronium_jar.stage_0",
                "I emptied a Crystal Matrix Essentia Jar, reinforced the seal with Neutronium Plates and fitted a buffer in place of the filter.<BR>The Neutronium Essentia Jar holds 16,000 units of a single kind of essentia. That leaves three places free on the shelf.");
        add("research.arcane_terminus.infinity_jar.notes",
                "I tried to allow for the thickness of the Infinity Plates in my measurements. Halfway through the calculation I began to doubt the usefulness of a ruler in this matter.");
        add("research.arcane_terminus.infinity_jar.stage_0",
                "I place an empty Neutronium Essentia Jar beneath the Transfinite Matrix and infuse it with Infinity Plates, Infinity Catalysts and Limit Alchemical Constructs.<BR>I have checked my figures twice. An Infinity Essentia Jar holds 256,000,000 units, all of the same kind.");
        add("research.arcane_terminus.blaze_cube_golem.title", "Blazing Cube Golem");
        add("golem.material.text.arcane_terminus.blaze_cube", "Fireproof. Walks on lava. Deliveries speed up smelting 20-fold for 60 seconds.");
        add("golem.material.arcane_terminus.crystal_matrix", "Crystal Matrix");
        add("research.arcane_terminus.crystal_matrix_golem.title", "Crystal Matrix Golem");
        add("golem.material.text.arcane_terminus.crystal_matrix", "Clever, deft and keen-eyed. Well suited to field work.");
        add("golem.material.arcane_terminus.neutron", "Neutronium");
        add("research.arcane_terminus.neutron_golem.title", "Neutronium Golem");
        add("golem.material.text.arcane_terminus.neutron", "A heavily armoured miner with room for two stacks.");
        add("golem.material.arcane_terminus.infinity", "Infinity");
        add("research.arcane_terminus.infinity_golem.title", "Infinity Golem");
        add("golem.material.text.arcane_terminus.infinity", "A self-mending miner, hauler and fighter.");

        add("gui.arcane_terminus.collapse", "Nine Realms • Black Hole");
        add("gui.arcane_terminus.collection", "Infinitus Collection");
        add("gui.arcane_terminus.limit_matrix_infusion", "Transfinite Infusion");
        add("jei.arcane_terminus.primordial_infusion_pillar",
                "Stack two Primordial Stone blocks at each diagonal corner around an Arcane Pedestal. Leave one block of air above the pedestal and place a Transfinite Matrix above it. Sprinkle Pulvis Philosophorum on the matrix to turn the eight stones into four pillars.");
        add("jei.arcane_terminus.iridescent_white_hole",
                "Work far from buildings. Sneak and right-click an Origin Jar with a wand. The jar explodes, releasing a great deal of flux and leaving an Iridescent White Hole.\n\nA block of redstone directly below it makes the enlarged white hole float above its original position. It pushes strongly within nine blocks and more weakly for another nine blocks.");
        add("gui.arcane_terminus.vis_cost", "Ambient Vis × %s");
        add("gui.arcane_terminus.node_cost", "Node aspects × %s");
        add("gui.arcane_terminus.node_imprint", "Node imprint only");
        add("itemGroup." + ArcaneTerminus.MODID, "Arcane Terminus");
        jade();

        addConfiguration("white_hole_scale", "Iridescent White Hole Scale");
        addConfiguration("white_hole_scale.tooltip", "Only affects white holes directly above a block of redstone. Defaults to 8×. Range 1–128×. Everyone sees the change on all white holes you place, including existing ones.");
        addConfiguration("white_hole_clearance", "Iridescent White Hole Clearance");
        addConfiguration("white_hole_clearance.tooltip", "Gap from the top of the block to the bottom of the enlarged shell when a block of redstone is directly below. Defaults to 16 blocks. Range 0–256. Everyone sees the change on all white holes you place, including existing ones.");
        addConfiguration("white_hole_view_chunks", "White Hole View Distance");
        addConfiguration("white_hole_view_chunks.tooltip", "Measured from the source chunk. Defaults to 16 chunks, range 1–32. Only loaded white holes are visible.");
        addConfiguration("white_hole_halo", "Iridescent White Hole Halo");
        addConfiguration("white_hole_halo.tooltip", "Show the halo around the white hole. On by default. Applies immediately.");
        addConfiguration("white_hole_light", "White Hole Surface Lighting");
        addConfiguration("white_hole_light.tooltip", "Visually illuminate nearby blocks around normal-sized white holes. Off by default. Applies immediately.");
        addConfiguration("infer_external_aspects", "Infer External Aspects");
        addConfiguration("infer_external_aspects.tooltip", "Infer 1–8 points of Spacetime or Cosmos from item function, recipe aspect totals and variety. Explicit mappings take priority. Off by default. Restart the server or reopen the singleplayer world.");
        addConfiguration("origin_jar_explosion_power", "Origin Jar Explosion Power");
        addConfiguration("origin_jar_explosion_power.tooltip", "Initial explosion power. Defaults to 16, from 1 to 64.");
        addConfiguration("origin_jar_blast_radius", "Origin Jar Blast Radius");
        addConfiguration("origin_jar_blast_radius.tooltip", "Base radius of block destruction in blocks. Defaults to 96, from 16 to 256.");
        addConfiguration("origin_jar_blast_fringe", "Origin Jar Blast Fringe");
        addConfiguration("origin_jar_blast_fringe.tooltip", "Maximum extension beyond the base radius in blocks. Defaults to 32, from 0 to 128.");
        addConfiguration("origin_jar_entity_damage", "Origin Jar Entity Damage");
        addConfiguration("origin_jar_entity_damage.tooltip", "Damage dealt to entities. Defaults to 100 million, from 1 to 1 trillion.");
        addConfiguration("origin_jar_respect_claims", "Origin Jar Claim Protection");
        addConfiguration("origin_jar_respect_claims.tooltip", "Skip claimed chunks during the blast. On by default.");
        addConfiguration("node_anchor_bubble", "Node Anchor Bubble");
        addConfiguration("node_anchor_bubble.tooltip", "Draw a bubble around anchored nodes. Enabled by default.");
        addConfiguration("collector_speed", "Collector Speed (%)");
        addConfiguration("collector_speed.tooltip", "Production speed for all tiers, in percent. Node bonuses still apply. Defaults to 100 percent. Range 10–1600. Applies immediately.");
        addConfiguration("collector_vis", "Basic Collector Vis Cost");
        addConfiguration("collector_vis.tooltip", "Local vis consumed per Infinitus Crystal. Defaults to 100 vis. Range 1–1000. Applies to the next crystal.");
        addConfiguration("compact_node_cost", "Dense Collector Aspect Cost");
        addConfiguration("compact_node_cost.tooltip", "Total node aspects consumed per Infinitus Crystal. Defaults to 100 points. Range 1–1000. Applies to the next crystal.");
        addConfiguration("dense_node_cost", "Denser Collector Aspect Cost");
        addConfiguration("dense_node_cost.tooltip", "Total node aspects consumed per Infinitus Crystal. Defaults to 10 points. Range 1–1000. Applies to the next crystal.");
        addConfiguration("urn_interval", "Urn Pulse Interval");
        addConfiguration("urn_interval.tooltip", "Game ticks between flux absorption pulses. Defaults to 5 ticks. Range 1–200. Applies immediately.");
        addConfiguration("urn_flux_per_seed", "Flux per Void Seed");
        addConfiguration("urn_flux_per_seed.tooltip", "Flux spent to produce one Void Seed. Defaults to 50 flux. Range 1–550. Applies immediately.");
        addConfiguration("urn_range", "Urn Range");
        addConfiguration("urn_range.tooltip", "Maximum chunk radius centered on the urn. Defaults to 8 chunks, range 1–32. The effective range never exceeds the server simulation distance. Applies immediately.");
        addConfiguration("smeltery_batch", "Smeltery Batch Size");
        addConfiguration("smeltery_batch.tooltip", "Maximum items smelted per tick. Defaults to 99 items. Range 1–99. Applies immediately.");
        addConfiguration("smeltery_transfer", "Smeltery Output Rate");
        addConfiguration("smeltery_transfer.tooltip", "Maximum essentia pushed per outlet per tick. Alembics can still draw independently. Defaults to 1 points. Range 1–64. Applies immediately.");
        addConfiguration("use_arcane_terminus_recipes", "Avaritia Recipes (Reserved)");
        addConfiguration("use_arcane_terminus_recipes.tooltip", "Retained for existing configurations. This version has no alternative Avaritia recipes.");

        add("aspect.arcane_terminus.spatiotempus", "Spatiotempus");
        add("aspect.arcane_terminus.spatiotempus.desc", "Space, time, distance, duration");
        add("aspect.arcane_terminus.spatiotempus.help", "Motion through the void.");
        add("aspect.arcane_terminus.cosmos", "Cosmos");
        add("aspect.arcane_terminus.cosmos.desc", "Stars, galaxies, the firmament");
        add("aspect.arcane_terminus.cosmos.help", "Starlight across spacetime.");
        add("aspect.arcane_terminus.infinitas", "Infinitas");
        add("aspect.arcane_terminus.infinitas.desc", "Boundless, endless, without limit");
        add("aspect.arcane_terminus.infinitas.help", "Never-ending.");
        add("aspect.arcane_terminus.terminus", "Terminus");
        add("aspect.arcane_terminus.terminus.desc", "End, limit, finality");
        add("aspect.arcane_terminus.terminus.help", "Where the void meets infinity.");

        addItem(ATItems.EXTREMELY_PRIMORDIAL_PEARL, "Extremely Primordial Pearl");
        addItem(ATItems.AKASHIC_RECORDS, "Akashic Records");
        addItem(ATItems.CRYSTAL_MATRIX_WAND_CAP, "Charged Crystal Matrix Cap");
        addItem(ATItems.INFINITY_WAND_CAP, "Infinity Wand Cap");
        add("item.arcane_terminus.infinity_neutronium_wand", "Infinity-Capped Neutronium Wand");
        add("wand.thaumaturge.cap.infinity", "Infinity");
        addTooltip("infinity_wand_cap", "One part in a hundred.");
        add("tooltip.arcane_terminus.crystal_matrix_neutronium_wand", "A little vis goes five times as far.");
        add("tooltip.arcane_terminus.inter_crystal_matrix_wand_cap", "Six channels awaiting a charge.");
        addTooltip("infinity_neutronium_wand", "A well of vis that never runs dry.");
        addItem(ATItems.INTER_CRYSTAL_MATRIX_WAND_CAP, "Inert Crystal Matrix Cap");
        addItem(ATItems.NEUTRONIUM_WAND_ROD, "Cosmic Neutronium Wand Rod");
        addItem(ATItems.ARCANE_SINGULARITY_FOCUS, "Arcane Singularity Focus");
        addItem(ATItems.INFINITY_SCRIBING_TOOLS, "Qalam and Everlasting Ink");
        addItem(ATItems.CAUSALITY_COLLAPSER_PEARL, "Causality Collapser Pearl");
        addItem(ATItems.CRYSTAL_MATRIX_PLATE, "Crystal Matrix Plate");
        addItem(ATItems.NEUTRON_PLATE, "Neutronium Plate");
        addItem(ATItems.INFINITY_PLATE, "Infinity Plate");
        addItem(ATItems.INFINITUS_CRYSTAL, "Infinitus Crystal");
        addItem(ATItems.PULVIS_PHILOSOPHORUM, "Pulvis Philosophorum");
        addTooltip("pulvis_philosophorum", "A thousand changes in a grain of dust.");
        addItem(ATItems.SIBYL_LEAF, "Sibyl's Leaf");
        addItem(ATItems.AEGIS_GIRDLE, "Aegis's Blessing");
        addItem(ATItems.LETHE_WATER, "Water of Lethe");
        addBlock(ATBlocks.HALAHALA_URN, "Urn of the Poison Sea");
        addTooltip("sibyl_leaf", "A thousand pages from a single leaf.");
        addTooltip("aegis_girdle", "As one shield breaks, another forms.");
        addTooltip("lethe_water", "One sip and care departs.");
        addTooltip("halahala_urn", "Poison from the Milk Ocean");
        addTooltip("neutronium_crucible", "Always full, always boiling, without a well or fire.");

        addBlock(ATBlocks.LIMIT_ALCHEMICAL_CONSTRUCT, "Limit Alchemical Construct");
        addBlock(ATBlocks.LIMIT_FRAME, "Limit Frame");
        addBlock(ATBlocks.NEUTRONIUM_CRUCIBLE, "Never-Dry Crucible");
        addBlock(ATBlocks.PRIMORDIAL_INFUSION_PILLAR, "Primordial Infusion Pillar");
        addBlock(ATBlocks.NEUTRONIUM_ALEMBIC, "Stellar Well Alembic");
        addBlock(ATBlocks.LIMIT_MATRIX, "Transfinite Matrix");
        addBlock(ATBlocks.PRIMORDIAL_STONE, "Primordial Stone");
        addBlock(ATBlocks.INFINITY_CHARGER, "Gushing Charger");
        addBlock(ATBlocks.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY, "Cosmic Neutronium Essentia Smeltery");
        addBlock(ATBlocks.NODE_ANCHOR, "Node Anchor");
        add("item.arcane_terminus.crystal_matrix_gauntlet", "Crystal Matrix Gauntlet");
        add("item.arcane_terminus.neutronium_gauntlet", "Cosmic Neutronium Gauntlet");
        add("item.arcane_terminus.infinity_gauntlet", "Infinity Gauntlet");
        addBlock(ATBlocks.CRYSTAL_MATRIX_JAR, "Crystal Matrix Essentia Jar");
        addBlock(ATBlocks.NEUTRONIUM_JAR, "Neutronium Essentia Jar");
        addBlock(ATBlocks.INFINITY_JAR, "Infinity Essentia Jar");
        add("tooltip.arcane_terminus.jar_amount", "Essentia %1$s / %2$s");
        addBlock(ATBlocks.ORIGIN_JAR, "Origin Jar");
        addBlock(ATBlocks.IRIDESCENT_WHITE_HOLE, "Iridescent White Hole");
        addBlock(ATBlocks.INFINITUS_COLLECTOR, "Infinitus Collector");
        addBlock(ATBlocks.INFINITUS_COLLECTOR_COMPACT, "Dense Infinitus Collector");
        addBlock(ATBlocks.INFINITUS_COLLECTOR_DENSE, "Denser Infinitus Collector");
        addBlock(ATBlocks.INFINITUS_COLLECTOR_ENDLESS, "Densest Infinitus Collector");

        addEntityType(ATEntities.CAUSALITY_COLLAPSER_PEARL, "Causality Collapser Pearl");
        addEntityType(ATEntities.PARADOX_BLACK_HOLE, "Paradox Black Hole");

        addTooltip("extremely_primordial_pearl", "The origin of the world.");
        addTooltip("akashic_record", "The weight of knowledge.");
        addTooltip("infinity_scribing_tools", "A river flows beneath the nib.");
        addTooltip("crystal_matrix_wand_cap", "Six currents through the crystal.");
        addTooltip("neutronium_wand_rod", "A handheld black hole.");
        addTooltip("arcane_singularity_focus", "Do not consume.");
        addTooltip("causality_collapser_pearl", "Remember to wear sunglasses");
        addTooltip("infinity_charger", "A kindness repaid as a gushing spring.");
        addTooltip("neutronium_alembic", "A galaxy distilled into a drop of dew.");
        addTooltip("cosmic_neutronium_essentia_smeltery", "Nothing goes to waste.");
        addTooltip("node_anchor", "You stay right here.");
        addTooltip("origin_jar", "The origin of all aspects.");
        addTooltip("neutron_plate", "All in order.");
        addTooltip("infinity_plate", "Not an invincible board.");
        addTooltip("limit_alchemical_construct", "Sage's material.");
        addTooltip("limit_frame", "Frame and rule.");
        addTooltip("infinitus_crystal", "Infinity in the palm of your hand.");
        addTooltip("infinitus_collector", "Grain by grain, a crystal grows.");

        add("research_category.arcane_terminus.arcane_terminus", "Terminus");

        addResearch("akashic_record", "Akashic Records",
                "I have learnt a good deal from Crimson Rites, though its author seems to have taken my knowledge of thaumaturgy rather for granted. Several passages I should very much like to understand consist of little more than a few aspect symbols." +
                        "<BR>The Akashic Records are said to contain everything a person has ever known. With the book and a Pech Wand at hand, I might at least find out what their owners knew of aspects.",
                "With the aid of an Infinity Catalyst I have managed to transcribe a small portion of the Akashic Records onto a single sheet of paper. Having read it, I can recognise even aspects I have never encountered." +
                        "<BR>Each copy can be read only once and grants 999 research points in each aspect. There are four exceptions. I have drawn their symbols on the next page.");

        addResearch("what_is_infinity", "What Is Infinity",
                "Of four aspects in the Akashic Records I have only the symbols. The first looks familiar. I can make it out quite readily if I draw Motus over Vacuos." +
                        "<BR>I shall start with those two at the research table and see what I can make of the others.",
                "For something to move through a void it must cover a distance, and that takes time. I have named the aspect formed by Motus and Vacuos Spatiotempus. Combined with Lux, it gives me Cosmos." +
                        "<BR>I had thought the sheer size of the universe sufficient to account for infinity. Yet I need only consider the phases of the moon. So long as they recur in order, I shall never finish counting the full moons." +
                        "<BR>Sure enough, Cosmos and Ordo yield Infinitas. The last aspect, Terminus, is composed of Infinitas and Vacuos. I confess I still do not quite understand that one.<BR>I have found Terminus in wither roses, echo shards and void metal. Ordinary singularities contain it as well.");

        addResearch("pulvis_philosophorum", "Pulvis Philosophorum",
                "Salis Mundus loses its potency with use. An Infinity Catalyst should allow me to repeat the transmutation, provided I can keep the grains from dispersing in the process.",
                "I have enclosed the grains of Salis Mundus in amber and ground the whole to a fine powder. I call it Pulvis Philosophorum." +
                        "<BR>A pinch of Pulvis Philosophorum works wherever I would ordinarily use Salis Mundus. The same pinch will serve again as often as I please.");

        addResearch("extremely_primordial_pearl", "Extremely Primordial Pearl",
                "Each use wears away a little of a Primordial Pearl. Yet even in the smallest fragment I can see aspects breaking down and recombining. I wonder if several pearls could replenish one another as this happens." +
                        "<BR>This will be an expensive experiment. I shall need eight perfectly intact Primordial Pearls.",
                "I placed one Primordial Pearl in the middle of the altar and infused it with the other seven. The resulting Extremely Primordial Pearl is no larger than the original, though the changes within it occur much faster." +
                        "<BR>Through my Thaumometer I can see an aspect vanish altogether, only to gather again elsewhere. I should like to draw off a single aspect and examine it separately.");

        add("research.arcane_terminus.primordial_stone.notes",
                "The Arcane Stone on which I rested the Extremely Primordial Pearl has acquired some of its magic. Long after removing the pearl I can still detect it even on the underside of the stone.");
        add("research.arcane_terminus.primordial_stone.stage_0",
                "Surrounding an Extremely Primordial Pearl with eight blocks of Arcane Stone on the Arcane Workbench yields four blocks of Primordial Stone. The work requires 64 crystals of each primal aspect and has a base cost of 500 vis." +
                        "<BR>I can retrieve the pearl afterwards. A second batch will give me enough stone to replace all four pillars of my infusion altar.");

        add("research.arcane_terminus.limit_matrix.notes",
                "The Runic Matrix draws essentia from the various sides of the altar at slightly different rates. This seldom matters until I attempt an infusion requiring a great deal of essentia. Then the altar is apt to become unstable." +
                        "<BR>I mean to set four Infinitus Crystals into the Runic Matrix, one for each pillar of Primordial Stone, to even out the flow.");
        add("research.arcane_terminus.limit_matrix.stage_0",
                "I still need my old infusion altar to make the Transfinite Matrix. For the new altar I place an Arcane Pedestal in the middle, leave one block of air above it and set the Transfinite Matrix over the gap. At each of the four diagonal corners I stack two blocks of Primordial Stone." +
                        "<BR>A sprinkling of Pulvis Philosophorum on the Transfinite Matrix forms the Primordial Infusion Pillars. I can then activate the altar with a wand as usual." +
                        "<BR>Infusion takes only a moment and carries no risk of instability. The altar accepts all my usual infusions. Those marked as Transfinite Infusions in these notes require this altar.");

        add("research.arcane_terminus.scan_item", "Scan %s with a Thaumometer");
        add("research.arcane_terminus.infinitus_collector.notes",
                "I can scarcely afford to put an Infinity Catalyst in the smeltery every time I need a little Infinitas essentia. I intend to alter a Neutronium Collector so that the local aura passes over an Extremely Primordial Pearl. I hope to grow crystals on its surface.");
        addResearch("infinitus_collector", "Infinitus Collector",
                "The Infinitus Collector ordinarily draws 100 vis from the aura in its chunk for each Infinitus Crystal it produces. Growth stops when there is too little vis and resumes as the aura recovers." +
                        "<BR>Collectors in the same chunk compete for vis. I had best spread them out." +
                        "<BR>I have included the methods for making both the Limit Frame and the Neutronium Plates it requires.");

        add("research.arcane_terminus.infinitus_collector_compact.notes",
                "The aura takes an awfully long time to recover. A Crystal Matrix should let me connect the collector directly to an aura node and draw aspects from it instead.");
        add("research.arcane_terminus.infinitus_collector_compact.stage_0",
                "With its top clear, the Dense Infinitus Collector can draw from up to three aura nodes within five blocks. Each Infinitus Crystal normally costs a total of 100 aspect points from these nodes. A Node Anchor puts a node beyond its reach." +
                        "<BR>In choosing nodes I must pay some attention to the variety of aspects they contain. The greater the variety, the faster the crystals grow." +
                        "<LINE>The Limit Alchemical Constructs I devised for this purpose also conduct essentia quite well. The recipe given here makes two at a time.");

        add("research.arcane_terminus.infinitus_collector_dense.notes",
                "A fine crust of crystals has formed on the inner walls of my Dense Infinitus Collector. I can scarcely scrape together a single usable Infinitus Crystal from it, yet it accounts for a good deal of the drain on my nodes.");
        add("research.arcane_terminus.infinitus_collector_dense.stage_0",
                "Having lined the chamber with Infinity Blocks, I need only 10 aspect points per Infinitus Crystal under ordinary conditions." +
                        "<BR>The Denser Infinitus Collector still needs a clear top and draws from up to three nodes within five blocks. A greater variety of aspects speeds up growth. Nodes protected by a Node Anchor remain out of reach.");

        add("research.arcane_terminus.infinitus_collector_endless.notes",
                "I should be able to put the repulsive force of an Iridescent White Hole to work growing Infinitus Crystals. To get crystals of the proper kind I shall still need an aura node to serve as a pattern.");
        add("research.arcane_terminus.infinitus_collector_endless.stage_0",
                "On first use the Densest Infinitus Collector must be allowed to copy the pattern of a node within two blocks. The node must be free of a Node Anchor. Once the pattern is recorded I can move the node away." +
                        "<BR>Further crystals grow without drawing on either the node or the local aura.");

        addResearch("sibyl_leaf", "Sibyl's Leaf",
                "If I peel the thin skin off a Shimmerleaf it soon grows back. I could save a great deal of paper if I could persuade the broader leaves of an oak to do the same.",
                "I can peel sheet after sheet from a Sibyl's Leaf. Each new layer is as sound as the last." +
                        "<BR>Carrying a Sibyl's Leaf supplies the paper I need for research. To obtain a loose sheet for other purposes I simply place the leaf in a crafting grid by itself. I can keep the leaf.");

        addResearch("qalam", "Qalam and Everlasting Ink",
                "When I peel a sheet from a Sibyl's Leaf before the ink dries, traces of it appear on the new layer. An Extremely Primordial Pearl might allow me to retain a little more ink in the veins of the leaf.",
                "I rolled a strip of the prepared leaf into the barrel of a pen. As each drop of ink leaves the nib another seeps from the veins to replace it." +
                        "<BR>I can use the Qalam and Everlasting Ink in place of Scribing Tools for research. It never needs refilling.");

        add("research.arcane_terminus.aegis_girdle.notes",
                "There is ample room on a Fancy Belt to embroider the runes for a shield. If I can imbue them with the protective properties of the Shield of the Earth Core, I shall have a hand free for spellcasting.");
        add("research.arcane_terminus.aegis_girdle.stage_0",
                "Wearing Aegis's Blessing adds 500 points to my runic shield. The instant the last point is spent, the Extremely Primordial Pearl restores the entire shield." +
                        "<BR>Even a single point left in the shield will keep the runes from taking effect.");

        add("research.arcane_terminus.lethe_water.notes",
                "Sanity Soap removes only some of my warp. Bath Salts afford me a little peace, but once they wear off the voices return." +
                        "<BR>An Echo Shard can hold a sound long after it has died away. Perhaps I can draw the voices out of my head and into one.");
        add("research.arcane_terminus.lethe_water.stage_0",
                "I hesitated for quite some time before drinking the Water of Lethe. As a precaution I copied out this entire book first." +
                        "<BR>All my warp is gone, even the portion I had expected to carry to my grave. I still remember everything I learnt.");

        add("research.arcane_terminus.crystal_matrix_plate.notes",
                "The crystals in a Crystal Matrix Ingot are very neatly aligned. By splitting it along the grain I should be able to bend the resulting sheets into wand caps.");
        add("research.arcane_terminus.crystal_matrix_plate.stage_0",
                "Three Crystal Matrix Ingots laid in a row yield three Crystal Matrix Plates. Even the offcuts bend without snapping. They might make a good lining for the rim of a jar.");

        add("research.arcane_terminus.infinity_plate.notes",
                "It takes quite some effort to hammer a Neutronium Ingot flat. I ought to try the method I used for Crystal Matrix Plates on both Neutronium and Infinity Ingots.");
        add("research.arcane_terminus.infinity_plate.stage_0",
                "A row of three Neutronium Ingots yields three Neutronium Plates. Infinity Ingots yield Infinity Plates in the same way. An even thickness makes fitting a wand cap or a jar lid a great deal easier.");

        add("research.arcane_terminus.crystal_matrix_gauntlet.notes",
                "When I channel a spell I can feel a faint pulse in my fingertips. I wonder how much closer together those pulses would come if I made finger caps from the material of a Charged Crystal Matrix Cap.");
        add("research.arcane_terminus.crystal_matrix_gauntlet.stage_0",
                "I infused a spare pair of Charged Void Metal Finger Caps, a matching focus setting and a Silverwood Magic Circuit Inlay separately. For the final infusion I put a gauntlet already fitted with the same void metal parts and silverwood inlay on the central pedestal.<BR>My usual focus now gives me sixteen casts for the vis I once spent on one. Each spell is sixteen times as powerful. The interval between pulses fell to an eighth of its former length. Charging and cooldown take an eighth as long too.");

        add("research.arcane_terminus.neutronium_gauntlet.notes",
                "I drew the gauntlet to the measurements of a Cosmic Neutronium Wand Rod. When I laid the rod along my forearm and bent my wrist, one end dug into the back of my hand. I shall have to take it apart during infusion.");
        add("research.arcane_terminus.neutronium_gauntlet.stage_0",
                "I infused the Crystal Matrix parts individually with Neutronium Plates and Infinitus Crystals. I put the rod on a side pedestal for the final infusion. Its two Extremely Primordial Pearls settled on either side of the cuff. The focus stayed in its setting.<BR>Compared with an ordinary gauntlet, the Cosmic Neutronium Gauntlet casts at sixty-four times the power for a sixty-fourth of the vis. Charging and cooldown take a thirty-second as long. The same goes for the interval between channeled casts.");

        add("research.arcane_terminus.infinity_gauntlet.notes",
                "There is just room for an Infinity Wand Cap between the two Extremely Primordial Pearls on the cuff. Could a focus draw all the vis it needs directly from the cap?");
        add("research.arcane_terminus.infinity_gauntlet.stage_0",
                "I prepared the Infinity parts at my usual infusion altar. The final step requires a Limit Matrix with the Cosmic Neutronium Gauntlet on the central pedestal.<BR>I chose my most expensive focus and kept the spell going for quite some time. The vis in the gauntlet stayed exactly where it was.<BR>The Infinity Gauntlet casts for free at 256 times the power of an ordinary gauntlet. Charging and cooldown take one tick each. A channeled spell fires every tick.");

        add("research.arcane_terminus.crystal_matrix_wand_cap.notes",
                "A Charged Void metal Cap reduces the cost of a spell to four fifths of the usual amount. I might save considerably more by conducting each primal vis separately to the tip of the wand. The grain of a Crystal Matrix Plate should suit the purpose nicely.");
        add("research.arcane_terminus.crystal_matrix_wand_cap.stage_0",
                "I have finished an Inert Crystal Matrix Cap. Though the six channels are quite separate, the vis follows whichever it reaches first." +
                        "<BR>I shall need a Primal Charm and an Infinitus Crystal to charge all six at once.");
        add("research.arcane_terminus.crystal_matrix_wand_cap.stage_1",
                "With Charged Crystal Matrix Caps fitted, the same spell costs only a fifth of the usual vis.");

        add("research.arcane_terminus.neutronium_wand_rod.notes",
                "A Staff Core of the Primal holds a good deal of vis but is rather long for a wand. A sheath of exceedingly dense neutronium might allow me to shorten it considerably.");
        add("research.arcane_terminus.neutronium_wand_rod.stage_0",
                "I set an Extremely Primordial Pearl into each end of a Staff Core of the Primal and sheathed the shaft in neutronium. The Cosmic Neutronium Wand Rod holds 9,999,999 vis of each primal aspect.");

        add("research.arcane_terminus.infinity_wand_cap.notes",
                "There is still some space between the channels in a Charged Crystal Matrix Cap. I intend to wrap it in an Infinity Plate and use an Eternal Singularity to direct escaping vis back into the rod.");
        add("research.arcane_terminus.infinity_wand_cap.stage_0",
                "Even on an ordinary rod, Infinity Caps reduce the cost of a spell to one hundredth of the usual amount." +
                        "<BR>A little vis still escapes. On removing the cap I traced the loss to the joint between cap and rod.");

        add("research.arcane_terminus.crystal_matrix_neutronium_wand.title",
                "Crystal Matrix Neutronium Wand");
        add("research.arcane_terminus.crystal_matrix_neutronium_wand.notes",
                "The Extremely Primordial Pearls protrude just far enough from the ends of the Cosmic Neutronium Wand Rod to meet the channels of a Charged Crystal Matrix Cap.");
        add("research.arcane_terminus.crystal_matrix_neutronium_wand.stage_0",
                "I lay the Cosmic Neutronium Wand Rod in the middle of the Arcane Workbench with a Charged Crystal Matrix Cap in the lower left and upper right corners. Casting with the Crystal Matrix Neutronium Wand costs a fifth of the usual vis." +
                        "<BR>It is quite heavy. Held in the main hand, it deals 50 base attack damage.");
        add("research.arcane_terminus.infinity_neutronium_wand.notes",
                "If I seat the Infinity Caps directly on the Extremely Primordial Pearls at either end of a Cosmic Neutronium Wand Rod, I should be able to make up that last small loss of vis.");
        add("research.arcane_terminus.infinity_neutronium_wand.stage_0",
                "Fitting a pair of Infinity Caps to a Cosmic Neutronium Wand Rod has finally given me a wand I need never recharge. The Infinity-Capped Neutronium Wand supplies unlimited vis of all six primal aspects." +
                        "<BR>Held in the main hand, it deals 1,000 base attack damage.");

        add("research.arcane_terminus.arcane_singularity_focus.notes",
                "I could fit a few more glyphs on a Blank Greater Focus, but I should have nowhere to cut the lines joining them." +
                        "<BR>A Causality Collapser distorts the space around it. I wonder if I can use it to carve several layers of glyphs inside the focus.");
        add("research.arcane_terminus.arcane_singularity_focus.stage_0",
                "I set four Endest Pearls around the Blank Greater Focus and used Extremely Primordial Pearls to conduct vis between the layers. The Arcane Singularity Focus can be inscribed at a Focal Manipulator as usual. Its maximum spell complexity is 256 times that of a Blank Greater Focus.");

        add("research.arcane_terminus.halahala_urn.notes",
                "An Ethereal Bloom clears taint from the ground, but flux remains in the aura. My Flux Condenser can scarcely keep up when I am busy with alchemy." +
                        "<BR>Void Seeds seem to thrive where the flux is thickest.");
        add("research.arcane_terminus.halahala_urn.stage_0",
                "I fed some of the collected flux to a Void Seed and soon had a second seed. That gives me a use for the surplus." +
                        "<BR>To gather flux from the surrounding countryside I shall first make a Creative Flux Sponge. A single sponge will suffice to infuse an empty Infinity Bucket.");
        add("research.arcane_terminus.halahala_urn.stage_1",
                "Right-clicking the Urn of the Poison Sea with a wand wakes it. Doing so while sneaking puts it to sleep. It clears taint, cures afflicted creatures and destroys tainted monsters within eight chunks, up to the simulation distance." +
                        "<BR>It normally draws up to 250 flux from each chunk every five ticks, or 1,000 per chunk per second. I can take the stored flux with me by breaking the urn." +
                        "<LINE>A Void Seed placed inside ordinarily yields another for every 50 flux spent. I can recover the original by sneaking and right-clicking with an empty hand." +
                        "<BR>With no seed inside, a sprinkling of Pulvis Philosophorum converts stored flux into vis. It replenishes the central five by five chunks around the urn before spreading farther afield.");

        add("research.arcane_terminus.cosmic_neutronium_essentia_smeltery.notes",
                "Even a Void Metal Essentia Smeltery fails to recover some of the aspects in its charge. I can afford the loss with common materials. I am rather less willing to sacrifice part of a Primordial Pearl." +
                        "<BR>I shall take apart a Dense Neutronium Collector and a Dense Neutronium Compressor to see how they handle such minute particles.");
        add("research.arcane_terminus.cosmic_neutronium_essentia_smeltery.stage_0",
                "The neutronium chamber does retain the essentia I used to lose. It accumulates so rapidly that I shall have to open several outlets in the chamber and fit them with Limit Alchemical Constructs.");
        add("research.arcane_terminus.cosmic_neutronium_essentia_smeltery.stage_1",
                "The Cosmic Neutronium Essentia Smeltery requires no fuel and recovers all the essentia in its charge." +
                        "<BR>It can break down up to 99 items per tick, though each outlet can pass only one unit of essentia per tick. It pays to use all the outlets when separating several types of essentia.");

        add("research.arcane_terminus.neutronium_alembic.notes",
                "An Essentia Reservoir gives me plenty of storage, but if the tubes run slowly the Arcane Alembic still fills up. I mean to fit a neutronium lining to the alembic itself.");
        add("research.arcane_terminus.neutronium_alembic.stage_0",
                "A Stellar Well Alembic holds over two billion units of essentia. Once the first drop has condensed it accepts only that type." +
                        "<BR>An infusion altar can draw directly from the Stellar Well Alembic. I can even dispense with the tubes if I set out jars within 24 blocks. The alembic first tops up jars holding the same essentia, then fills empty jars with the right label. Only when neither has room will it start an unlabelled jar.");

        add("research.arcane_terminus.neutronium_crucible.notes",
                "An Everfull Urn saves me the trouble of filling my crucible, but after each addition of cold water I still have to wait for it to boil. I mean to build two Everfull Urns into the sides and heat the water on its way in.");
        add("research.arcane_terminus.neutronium_crucible.stage_0",
                "The water in Never-Dry Crucible is always boiling. I can begin work as soon as I set it down, even without a fire beneath it." +
                        "<BR>Breaking the crucible lets me carry away the aspects left inside. To discard them I can sneak and right-click it with an empty hand. This releases no flux.");

        add("research.arcane_terminus.node_anchor.notes",
                "A Node Stabilizer prevents nearby nodes from devouring one another, yet I can still draw vis from a weak node with my wand. To protect it properly I need to close off that avenue as well.");
        add("research.arcane_terminus.node_anchor.stage_0",
                "Since fitting a lodestone to an Advanced Node Stabilizer I have been unable to draw so much as a trickle of vis from the node. The node itself is changing much as it does under a Node Transducer. I shall leave it running a little longer.");
        add("research.arcane_terminus.node_anchor.stage_1",
                "A Node Anchor immediately above or below a node prevents wands from tapping it directly. Infinitus Collectors will pass it over as well. After about 50 seconds even a fading node becomes a pure, bright, energized node.<BR>A redstone signal safely discharges the node. Remove the signal to start charging it again. Breaking the last active anchor while the node is energized may leave the node unstable or fading. It may even explode.");

        add("research.arcane_terminus.infinity_charger.notes",
                "The limited reach of my Workbench Charger has obliged me to move my entire workbench to a richer aura for a few particularly costly projects. I should be able to draw on more distant aura with an Infinitus Crystal and make some use of nearby energized nodes as well.");
        add("research.arcane_terminus.infinity_charger.stage_0",
                "The Gushing Charger fits directly above an Arcane Workbench or a Focal Manipulator. I can draw on considerably more vis for my work, yet afterwards the local aura measures exactly as it did before." +
                        "<BR>The limit for a single operation is about 2.718 times the available aura. More precisely, I add up the vis in all loaded chunks within simulation distance of the chunk I stand in, multiply by e and round down." +
                        "<BR>If I leave a wand in the wand slot of the Arcane Workbench, the charger also draws the vis it lacks from energized nodes within eight chunks.");

        add("research.arcane_terminus.origin_jar.notes",
                "A labelled Warded Jar draws only the specified essentia from a tube. Perhaps I can draw a single aspect out of an Extremely Primordial Pearl in much the same way. A phial should do for a start.");
        add("research.arcane_terminus.origin_jar.stage_0",
                "Changing the label gives me a different sort of essentia in the phial. Evidently the suction of the tube is enough to select the aspect I want." +
                        "<BR>If I draw too quickly the pearl cannot replenish that aspect in time. I shall try using an Eternal Singularity to hold it at the point when the first drop condenses.");
        add("research.arcane_terminus.origin_jar.stage_1",
                "With an Essentia Tube fitted to the top, the Origin Jar supplies as much of the requested essentia as I care to draw. I can change the request without emptying the jar first." +
                        "<BR>It will not accept a drop of essentia from outside. I must take particular care with the seal at the mouth of the jar. The pressure behind it is considerable.");

        add("research.arcane_terminus.iridescent_white_hole.notes",
                "Even loosening the seal on the Origin Jar a little pushes objects away from its mouth. I shall move it to an open field well away from home before I undo the seal completely with my wand.");
        add("research.arcane_terminus.iridescent_white_hole.stage_0",
                "Sneaking and right-clicking the Origin Jar with a wand breaks the seal. The jar explodes violently, releasing a great deal of flux and leaving an Iridescent White Hole in its place." +
                        "<BR>It repels creatures and loose items strongly within nine blocks, pushing harder the closer they get. Thrown objects bounce back. The next nine blocks exert only a gentle push. Infinity Golems and anyone wearing a full suit of Infinity armor can pass freely." +
                        "<BR>With a block of redstone directly beneath it the white hole rises, grows and lights up its surroundings. The force still acts from the original position. Removing the block restores it to its former state.");

        add("research.arcane_terminus.causality_collapser_pearl.notes",
                "The pull of a shattered Endest Pearl lasts only a short while. Sealing a Causality Collapser inside it with the Transfinite Matrix might allow the black hole to persist.");
        add("research.arcane_terminus.causality_collapser_pearl.stage_0",
                "A thrown Causality Collapser Pearl flies level for a short distance before it starts to fall. It explodes on striking a block or creature and leaves a Paradox Black Hole behind." +
                        "<BR>To collapse the core of the Furnace of the Nine Realms I must aim through the mouth at the very centre of the red supergiant. Striking the wall will set the pearl off just as readily.");

        add("research.arcane_terminus.paradox_black_hole.notes",
                "Seen past the edge of the Paradox Black Hole, the distant tower seems to have two spires. I shall take my spyglass a little farther back for a better look.");
        add("research.arcane_terminus.paradox_black_hole.stage_0",
                "A slight movement of the spyglass brought the two spires together again. The pull of the Paradox Black Hole seems strong enough to bend light passing close to it." +
                        "<BR>Long after the explosion, nearby creatures and dropped items are still drawn towards its centre.");

        add("research.arcane_terminus.blaze_cube_golem.notes",
                "A Blaze Cube is quite hot and surprisingly light. A golem made from these cubes might even heat the furnace as it delivers the next load.");
        add("research.arcane_terminus.blaze_cube_golem.stage_0",
                "For a Blazing Cube Golem of the usual design the Golem Press needs six Blaze Cubes, two Complex Arcane Mechanisms and a Clockwork Mind. It carries two stacks at once and is immune to fire and explosions." +
                        "<BR>When it delivers supplies under orders from a seal, a furnace, blast furnace, smoker, Infernal Furnace or ordinary Essentia Smeltery works at twenty times its usual speed for one minute. Each fresh delivery starts the minute over.");

        add("research.arcane_terminus.crystal_matrix_golem.notes",
                "I need a golem with better eyesight to tend my fields. Crystal Matrix Plates are light and take an excellent polish. I could grind two into lenses and fit them directly into the head.");
        add("research.arcane_terminus.crystal_matrix_golem.stage_0",
                "The Crystal Matrix Golem sees a long way and has very nimble fingers. It readily understands complicated instructions and is well suited to harvesting crops or using items at the bidding of a seal." +
                        "<BR>The usual design calls for nine Crystal Matrix Plates at the Golem Press.");

        add("research.arcane_terminus.neutron_golem.notes",
                "Neutronium Plates are rather heavy for a golem. I have seen Neutronium Gears move some remarkably heavy machinery. If I copy the shape of their teeth in a Complex Arcane Mechanism, the joints should move freely.");
        add("research.arcane_terminus.neutron_golem.stage_0",
                "The Neutronium Golem walks slowly but makes short work of stone and can bring back two stacks at a time. Its thick armour withstands blows, fire and explosions." +
                        "<BR>For the usual design I shall need twelve Neutronium Plates at the Golem Press.");

        add("research.arcane_terminus.infinity_golem.notes",
                "Fine cracks in armour made from Infinity Plates close up of their own accord. I shall use the same material for the joints to spare myself the trouble of recalling injured golems for repairs.");
        add("research.arcane_terminus.infinity_golem.stage_0",
                "Even the simplest Infinity Golem takes fifteen Infinity Plates. It repairs itself and can fly without a supply of vis or essentia." +
                        "<BR>It has keen eyesight and can mine, harvest, carry goods and stand guard as directed by seals. Its armour protects it from fire and explosions and makes it quite suitable for combat.");

        add("research.arcane_terminus.omniseal.notes",
                "Many control seals share much of their inscription. Both collection and stocking, for instance, require instructions as to which items a golem should pick up. An Infinity Plate would let me revise the inscription just before placing the seal.");
        add("research.arcane_terminus.omniseal.stage_0",
                "Right-clicking the air with an Omniseal cycles through eleven jobs. I can sneak and right-click to go back. I then place it on a block as usual. Each placed seal gives one order." +
                        "<BR>I still use the Golemancer's Bell to set filters and adjust the working area. Where an area can be set it may span up to 80 blocks. The golem must have the traits required for the job.");

        add("research.arcane_terminus.devourer_chest.notes",
                "A Hungry Chest picks up after me, but I still have to sort the empty phials from the ingredients by hand. I might borrow the part of an advanced collection seal that tells golems which items to pick up.");
        add("research.arcane_terminus.devourer_chest.stage_0",
                "The Devourer's Chest gathers nearby drops into an Infinity Chest channel. Right-click with a wand or use the switch inside to toggle collection and sorting. Left-click the range button to expand the area by one block on each side, cycling from 33×33×33 back to 3×3×3. It remembers the channel when broken and placed elsewhere." +
                        "<BR>I leave samples in containers touching its four sides. Matching items go to those containers, even taking names and enchantments into account. Items with no matching sample go to the container underneath." +
                        "<BR>A redstone signal suspends both collection and sorting while I change the samples.");

        add("research.arcane_terminus.nine_realms_furnace.notes",
                "Even the heat of an Infernal Furnace pales beside that of a Star Fuel Block. With pillars of Blaze Cube Blocks supporting the four corners I could try kindling a red supergiant inside the furnace.");
        add("research.arcane_terminus.nine_realms_furnace.stage_0",
                "The Furnace of the Nine Realms is a solid cube three blocks to a side. Each corner pillar takes three Blaze Cube Blocks. A Limit Alchemical Construct occupies the centre of each face, a Star Fuel Block the very centre and Limit Frames the remaining eight spaces. I sprinkle Pulvis Philosophorum on the intended front.<BR>I feed it from above and collect the products at the front. The red supergiant smelts up to 9,000 items per tick without fuel or flux. Ores and raw ores yield nine times the usual amount, and ore clusters yield 81 times as much. Blocks of raw ore yield as much as their contents would separately. A single Block of Raw Iron gives me 81 Iron Ingots. In the stellar state the chance of each possible by-product is multiplied by 81, up to a certainty.<LINE>Throwing a Causality Collapser Pearl through the mouth into the centre of the red supergiant collapses it into a black hole. Mind the walls! To resume smelting I must rebuild the furnace.<BR>Feeding the black hole 81 Blocks of Diamond gives me a Diamond Singularity. Other materials that form singularities work in much the same way. Each kind of block is counted separately.<BR>Nine ordinary singularities form an Eternal Singularity and 81 Infinitus Crystals form an Infinity Catalyst. Any 81 miscellaneous items together form a Neutronium Ingot. Eternal Singularities, Infinity Catalysts and Neutronium Ingots pass through unchanged.");

        add("research.arcane_terminus.myriad_thaumatorium.notes",
                "With the Never-Dry Crucible in place of the ordinary crucible beneath a Thaumatorium, I should be able to brew much faster. To keep up with the demand for essentia I shall need two Limit Alchemical Constructs.");
        add("research.arcane_terminus.myriad_thaumatorium.stage_0",
                "I stack two Limit Alchemical Constructs on the Never-Dry Crucible and sprinkle Pulvis Philosophorum on the side where I want the products to emerge. The Myriad Thaumatorium accepts Essentia Tubes on either side and at the back. The crucible must remain in place.<BR>Inserting a catalyst and selecting a product teaches it the recipe. Selecting it again makes it forget. It remembers 32 recipes and favours the last one selected when several use the same catalyst.<BR>The tower draws all the essentia for one recipe at once, provided the connected vessels can supply it. The product emerges at once, without releasing any flux. A redstone signal suspends brewing.");

        add("research.arcane_terminus.erudite_matrix.notes",
                "A Mnemonic Matrix adds very few recipes to the memory of a Thaumatorium. The Akashic Records contain a remarkable amount of knowledge in a few pages. I see no reason why I cannot employ the same method here.");
        add("research.arcane_terminus.erudite_matrix.stage_0",
                "An Erudite Matrix fits on either side, the back or the top of a Thaumatorium or Myriad Thaumatorium. One allows it to remember 512 recipes, two allow 1,024 and each further matrix adds another 512." +
                        "<BR>Removing a matrix hides the last recipes on the list. Replacing it on the same machine reveals them in their original order." +
                        "<BR>I can look up a recipe by inserting a catalyst or searching for the product by name. Removing the catalyst shows the recipes I have selected.");

        add("wand.thaumaturge.cap.crystal_matrix", "Charged Crystal Matrix");
        add("wand.thaumaturge.rod.neutronium", "Cosmic Neutronium");

        add("singularity.arcane_terminus.brass", "Brass");
        add("singularity.arcane_terminus.thaumium", "Thaumium");
        add("singularity.arcane_terminus.void", "Void");

        addMessage("urn.running", "The Urn of the Poison Sea begins absorbing flux");
        addMessage("urn.stopped", "The Urn of the Poison Sea falls dormant");
        add("item.arcane_terminus.focus_setting_crystal_matrix", "Charged Crystal Matrix Focus Setting");
        add("item.arcane_terminus.finger_caps_crystal_matrix", "Charged Crystal Matrix Finger Caps");
        add("item.arcane_terminus.magic_circuit_inlay_crystal_matrix", "Charged Crystal Matrix Magic Circuit Inlay");
        add("item.arcane_terminus.focus_setting_neutronium", "Cosmic Neutronium Focus Setting");
        add("item.arcane_terminus.finger_caps_neutronium", "Cosmic Neutronium Finger Caps");
        add("item.arcane_terminus.magic_circuit_inlay_neutronium", "Cosmic Neutronium Magic Circuit Inlay");
        add("item.arcane_terminus.focus_setting_infinity", "Infinity Focus Setting");
        add("item.arcane_terminus.finger_caps_infinity", "Infinity Finger Caps");
        add("item.arcane_terminus.magic_circuit_inlay_infinity", "Infinity Magic Circuit Inlay");
        add("jade.arcane_terminus.nine_realms_furnace.crafting", "Crafting:");
        add("jade.arcane_terminus.nine_realms_furnace.stored", "Stored:");
        add("jade.arcane_terminus.nine_realms_furnace.star", "Stellar");
        add("jade.arcane_terminus.nine_realms_furnace.black_hole", "Black Hole");
        add("jade.arcane_terminus.node_anchor.off", "Node Anchor offline");
        add("jade.arcane_terminus.node_anchor.progress", "Charging %s%%");
        add("jade.arcane_terminus.node_anchor.done", "Pure, bright and energized");
        addMessage("charger_short", "Not enough aura in simulation range");
        addMessage("locked", "Requires further research");
    }

    private void jade() {
        for (var option : JadeOption.values()) add(option.key, option.enUs);
        add("jade.arcane_terminus.halahala_urn.running", "%s flux (absorbing)");
        add("jade.arcane_terminus.halahala_urn.stopped", "%s flux (dormant)");
        add("jade.arcane_terminus.halahala_urn.pending", "Void Seeds ready: %s");

        add("jade.arcane_terminus.origin_jar.supply", "∀%1$s ∈ %2$s, N(%1$s) ≡ %3$s");
        add("jade.arcane_terminus.origin_jar.contents", "Essentia types: %s");
        add("jade.arcane_terminus.origin_jar.connection", "Output: Top");
        add("jade.arcane_terminus.origin_jar.request", "Tube request: %s");
        add("jade.arcane_terminus.infinitus_collector.progress", "Crystallization: %s");
        add("jade.arcane_terminus.infinitus_collector.aspect_complexity", "Aspect types supplied: %s");
    }

    private void addResearch(String researchId, String title, String... stage) {
        add("research.%s.%s.title".formatted(ArcaneTerminus.MODID, researchId), title);
        for (int i = 0; i < stage.length; i++) {
            add("research.%s.%s.stage_%d".formatted(ArcaneTerminus.MODID, researchId, i), stage[i]);
        }
    }


    private void addMessage(String id, String translations) {
        add("message.%s.%s".formatted(ArcaneTerminus.MODID, id), translations);
    }

    private void addTooltip(String id, String translations) {
        add("tooltip.%s.%s".formatted(ArcaneTerminus.MODID, id), translations);
    }

    private void addConfiguration(String configID, String translations) {
        add("%s.configuration.%s".formatted(ArcaneTerminus.MODID, configID), translations);
    }


    @Override
    public @NonNull String getName() {
        return "Arcane Terminus EnUs";
    }
}
