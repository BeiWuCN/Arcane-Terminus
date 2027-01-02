package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.item.EssentiaJarItem;
import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.item.AegisGirdleItem;
import com.beiwu.arcaneterminus.item.AkashicRecordsItem;
import com.beiwu.arcaneterminus.item.CausalityCollapserPearlItem;
import com.beiwu.arcaneterminus.item.FormedDeviceItem;
import com.beiwu.arcaneterminus.item.HalahalaUrnItem;
import com.beiwu.arcaneterminus.item.InfinitusCollectorItem;
import com.beiwu.arcaneterminus.item.InfinityScribingToolsItem;
import com.beiwu.arcaneterminus.item.LetheWaterItem;
import com.beiwu.arcaneterminus.item.MyriadThaumatoriumItem;
import com.beiwu.arcaneterminus.item.NeutroniumCrucibleItem;
import com.beiwu.arcaneterminus.item.OmnisealItem;
import com.beiwu.arcaneterminus.item.PulvisPhilosophorumItem;
import com.beiwu.arcaneterminus.item.SibylLeafItem;
import com.leclowndu93150.thaumaturge.content.spell.item.FocusItem;
import com.leclowndu93150.thaumaturge.content.wands.ItemWandCap;
import com.leclowndu93150.thaumaturge.content.wands.ItemWandRod;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import committee.nova.mods.avaritia.init.registry.ModRarities;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ATItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ArcaneTerminus.MODID);

    public static final DeferredItem<BlockItem> DEVOURER_CHEST = ITEMS.registerSimpleBlockItem(ATBlocks.DEVOURER_CHEST,
            new Item.Properties().rarity(ModRarities.LEGEND.getValue()));
    public static final DeferredItem<BlockItem> ERUDITE_MATRIX = ITEMS.registerSimpleBlockItem(ATBlocks.ERUDITE_MATRIX,
            new Item.Properties().rarity(ModRarities.LEGEND.getValue()));
    public static final DeferredItem<MyriadThaumatoriumItem> MYRIAD_THAUMATORIUM = ITEMS.registerItem("myriad_thaumatorium",
            MyriadThaumatoriumItem::new,
            new Item.Properties().rarity(ModRarities.LEGEND.getValue()));
    public static final DeferredItem<FormedDeviceItem> NINE_REALMS_FURNACE = ITEMS.registerItem("nine_realms_furnace",
            p -> new FormedDeviceItem(ATBlocks.NINE_REALMS_FURNACE.get(), p),
            new Item.Properties().rarity(ModRarities.LEGEND.getValue()));
    public static final DeferredItem<OmnisealItem> OMNISEAL = ITEMS.registerItem("omniseal", OmnisealItem::new,
            new Item.Properties().rarity(ModRarities.COSMIC.getValue()));

    public static final DeferredItem<Item> EXTREMELY_PRIMORDIAL_PEARL = ITEMS.registerSimpleItem(
            "extremely_primordial_pearl",
            new Item.Properties().rarity(ModRarities.LEGEND.getValue()));

    public static final DeferredItem<AkashicRecordsItem> AKASHIC_RECORDS = ITEMS.registerItem(
            "akashic_record",
            AkashicRecordsItem::new,
            new Item.Properties().rarity(Rarity.EPIC));

    public static final DeferredItem<Item> INTER_CRYSTAL_MATRIX_WAND_CAP = ITEMS.registerSimpleItem(
            "inter_crystal_matrix_wand_cap");

    public static final DeferredItem<ItemWandCap> CRYSTAL_MATRIX_WAND_CAP = ITEMS.registerItem(
            "crystal_matrix_wand_cap",
            props -> new ItemWandCap(props, ATWandParts.CRYSTAL_MATRIX),
            new Item.Properties()
                    .rarity(Rarity.RARE));

    public static final DeferredItem<ItemWandCap> INFINITY_WAND_CAP = ITEMS.registerItem(
            "infinity_wand_cap",
            props -> new ItemWandCap(props, ATWandParts.INFINITY),
            new Item.Properties().rarity(ModRarities.COSMIC.getValue()));

    public static final DeferredItem<ItemWandRod> NEUTRONIUM_WAND_ROD = ITEMS.registerItem(
            "neutronium_wand_rod",
            props -> new ItemWandRod(props, ATWandParts.NEUTRONIUM),
            new Item.Properties()
                    .rarity(Rarity.EPIC));

    public static final DeferredItem<FocusItem> ARCANE_SINGULARITY_FOCUS = ITEMS.registerItem(
            "arcane_singularity_focus",
            FocusItem::new,
            new Item.Properties()
                    .stacksTo(1)
                    .rarity(ModRarities.COSMIC.getValue()));

    public static final DeferredItem<InfinityScribingToolsItem> INFINITY_SCRIBING_TOOLS = ITEMS.registerItem(
            "infinity_scribing_tools",
            InfinityScribingToolsItem::new,
            new Item.Properties()
                    .stacksTo(1)
                    .rarity(ModRarities.LEGEND.getValue())
                    .durability(InfinityScribingToolsItem.MAX_DAMAGE));

    public static final DeferredItem<CausalityCollapserPearlItem> CAUSALITY_COLLAPSER_PEARL = ITEMS.registerItem(
            "causality_collapser_pearl",
            CausalityCollapserPearlItem::new,
            new Item.Properties()
                    .stacksTo(16)
                    .rarity(ModRarities.COSMIC.getValue()));

    public static final DeferredItem<Item> INFINITUS_CRYSTAL = ITEMS.registerSimpleItem(
            "infinitus_crystal",
            new Item.Properties()
                    .stacksTo(64)
                    .rarity(ModRarities.LEGEND.getValue()));

    public static final DeferredItem<PulvisPhilosophorumItem> PULVIS_PHILOSOPHORUM = ITEMS.registerItem(
            "pulvis_philosophorum", PulvisPhilosophorumItem::new,
            new Item.Properties().rarity(Rarity.RARE));

    public static final DeferredItem<SibylLeafItem> SIBYL_LEAF = ITEMS.registerItem(
            "sibyl_leaf", SibylLeafItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));

    public static final DeferredItem<AegisGirdleItem> AEGIS_GIRDLE = ITEMS.registerItem(
            "aegis_girdle", AegisGirdleItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));

    public static final DeferredItem<LetheWaterItem> LETHE_WATER = ITEMS.registerItem(
            "lethe_water", LetheWaterItem::new, new Item.Properties().stacksTo(16).rarity(Rarity.EPIC));

    static {
        ITEMS.addAlias(ArcaneTerminus.identifier("halahala_cauldron"), ArcaneTerminus.identifier("halahala_urn"));
        ITEMS.addAlias(ArcaneTerminus.identifier("blaze_cube_movement"), TTItems.MECHANISM_COMPLEX.getId());
        ITEMS.addAlias(ArcaneTerminus.identifier("crystal_matrix_movement"), TTItems.MECHANISM_COMPLEX.getId());
        ITEMS.addAlias(ArcaneTerminus.identifier("neutron_movement"), TTItems.MECHANISM_COMPLEX.getId());
        ITEMS.addAlias(ArcaneTerminus.identifier("infinity_movement"), TTItems.MECHANISM_COMPLEX.getId());
    }

    public static final DeferredItem<HalahalaUrnItem> HALAHALA_URN = ITEMS.registerItem(
            "halahala_urn", HalahalaUrnItem::new, new Item.Properties().stacksTo(1).rarity(ModRarities.LEGEND.getValue()));

    public static final DeferredItem<Item> CRYSTAL_MATRIX_PLATE = ITEMS.registerSimpleItem("crystal_matrix_plate",
            new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> FOCUS_SETTING_CRYSTAL_MATRIX = ITEMS.registerSimpleItem("focus_setting_crystal_matrix", new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> FINGER_CAPS_CRYSTAL_MATRIX = ITEMS.registerSimpleItem("finger_caps_crystal_matrix", new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> MAGIC_CIRCUIT_INLAY_CRYSTAL_MATRIX = ITEMS.registerSimpleItem("magic_circuit_inlay_crystal_matrix", new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> FOCUS_SETTING_NEUTRONIUM = ITEMS.registerSimpleItem("focus_setting_neutronium", new Item.Properties().rarity(Rarity.EPIC));
    public static final DeferredItem<Item> FINGER_CAPS_NEUTRONIUM = ITEMS.registerSimpleItem("finger_caps_neutronium", new Item.Properties().rarity(Rarity.EPIC));
    public static final DeferredItem<Item> MAGIC_CIRCUIT_INLAY_NEUTRONIUM = ITEMS.registerSimpleItem("magic_circuit_inlay_neutronium", new Item.Properties().rarity(Rarity.EPIC));
    public static final DeferredItem<Item> FOCUS_SETTING_INFINITY = ITEMS.registerSimpleItem("focus_setting_infinity", new Item.Properties().rarity(Rarity.EPIC));
    public static final DeferredItem<Item> FINGER_CAPS_INFINITY = ITEMS.registerSimpleItem("finger_caps_infinity", new Item.Properties().rarity(Rarity.EPIC));
    public static final DeferredItem<Item> MAGIC_CIRCUIT_INLAY_INFINITY = ITEMS.registerSimpleItem("magic_circuit_inlay_infinity", new Item.Properties().rarity(Rarity.EPIC));

    public static final DeferredItem<Item> NEUTRON_PLATE = ITEMS.registerSimpleItem("neutron_plate",
            new Item.Properties().rarity(Rarity.EPIC));
    public static final DeferredItem<Item> INFINITY_PLATE = ITEMS.registerSimpleItem("infinity_plate",
            new Item.Properties().rarity(ModRarities.LEGEND.getValue()));

    public static final DeferredItem<BlockItem> LIMIT_ALCHEMICAL_CONSTRUCT =
            ITEMS.registerSimpleBlockItem(ATBlocks.LIMIT_ALCHEMICAL_CONSTRUCT,
            new Item.Properties().rarity(ModRarities.LEGEND.getValue()));

    public static final DeferredItem<BlockItem> LIMIT_FRAME =
            ITEMS.registerSimpleBlockItem(ATBlocks.LIMIT_FRAME,
            new Item.Properties().rarity(ModRarities.LEGEND.getValue()));

    public static final DeferredItem<BlockItem> INFINITY_CHARGER =
            ITEMS.registerSimpleBlockItem(ATBlocks.INFINITY_CHARGER,
            new Item.Properties().rarity(ModRarities.LEGEND.getValue()));

    public static final DeferredItem<BlockItem> COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY =
            ITEMS.registerSimpleBlockItem(ATBlocks.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY,
            new Item.Properties().rarity(Rarity.EPIC));

    public static final DeferredItem<BlockItem> NODE_ANCHOR =
            ITEMS.registerSimpleBlockItem(ATBlocks.NODE_ANCHOR,
            new Item.Properties().rarity(Rarity.RARE));

    public static final DeferredItem<EssentiaJarItem> CRYSTAL_MATRIX_JAR =
            ITEMS.registerItem("crystal_matrix_jar", properties -> new EssentiaJarItem(ATBlocks.CRYSTAL_MATRIX_JAR.get(), properties),
            new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<EssentiaJarItem> NEUTRONIUM_JAR =
            ITEMS.registerItem("neutronium_jar", properties -> new EssentiaJarItem(ATBlocks.NEUTRONIUM_JAR.get(), properties),
            new Item.Properties().rarity(Rarity.EPIC));
    public static final DeferredItem<EssentiaJarItem> INFINITY_JAR =
            ITEMS.registerItem("infinity_jar", properties -> new EssentiaJarItem(ATBlocks.INFINITY_JAR.get(), properties),
            new Item.Properties().rarity(ModRarities.COSMIC.getValue()));
    public static final DeferredItem<BlockItem> ORIGIN_JAR =
            ITEMS.registerSimpleBlockItem(ATBlocks.ORIGIN_JAR,
            new Item.Properties().rarity(ModRarities.COSMIC.getValue()));
    public static final DeferredItem<BlockItem> IRIDESCENT_WHITE_HOLE =
            ITEMS.registerItem("iridescent_white_hole", properties -> new com.beiwu.arcaneterminus.item.WhiteHoleItem(ATBlocks.IRIDESCENT_WHITE_HOLE.get(), properties),
                    new Item.Properties().rarity(ModRarities.COSMIC.getValue()));

    public static final DeferredItem<InfinitusCollectorItem> INFINITUS_COLLECTOR = ITEMS.registerItem(
            "infinitus_collector",
            props -> new InfinitusCollectorItem(ATBlocks.INFINITUS_COLLECTOR.get(), props),
            new Item.Properties().rarity(Rarity.RARE));

    public static final DeferredItem<InfinitusCollectorItem> INFINITUS_COLLECTOR_COMPACT = ITEMS.registerItem(
            "infinitus_collector_compact",
            props -> new InfinitusCollectorItem(ATBlocks.INFINITUS_COLLECTOR_COMPACT.get(), props),
            new Item.Properties().rarity(Rarity.EPIC));

    public static final DeferredItem<InfinitusCollectorItem> INFINITUS_COLLECTOR_DENSE = ITEMS.registerItem(
            "infinitus_collector_dense",
            props -> new InfinitusCollectorItem(ATBlocks.INFINITUS_COLLECTOR_DENSE.get(), props),
            new Item.Properties().rarity(ModRarities.LEGEND.getValue()));

    public static final DeferredItem<InfinitusCollectorItem> INFINITUS_COLLECTOR_ENDLESS = ITEMS.registerItem(
            "infinitus_collector_endless",
            props -> new InfinitusCollectorItem(ATBlocks.INFINITUS_COLLECTOR_ENDLESS.get(), props),
            new Item.Properties().rarity(ModRarities.COSMIC.getValue()));

    public static final DeferredItem<BlockItem> PRIMORDIAL_STONE =
            ITEMS.registerSimpleBlockItem(ATBlocks.PRIMORDIAL_STONE,
            new Item.Properties().rarity(Rarity.UNCOMMON));

    public static final DeferredItem<BlockItem> PRIMORDIAL_INFUSION_PILLAR =
            ITEMS.registerSimpleBlockItem(ATBlocks.PRIMORDIAL_INFUSION_PILLAR,
            new Item.Properties().rarity(Rarity.RARE));

    public static final DeferredItem<BlockItem> LIMIT_MATRIX =
            ITEMS.registerSimpleBlockItem(ATBlocks.LIMIT_MATRIX,
            new Item.Properties().rarity(ModRarities.COSMIC.getValue()));

    public static final DeferredItem<BlockItem> NEUTRONIUM_ALEMBIC =
            ITEMS.registerSimpleBlockItem(ATBlocks.NEUTRONIUM_ALEMBIC,
            new Item.Properties().rarity(Rarity.EPIC));

    public static final DeferredItem<BlockItem> NEUTRONIUM_CRUCIBLE =
            ITEMS.registerItem("neutronium_crucible", NeutroniumCrucibleItem::new,
            new Item.Properties().rarity(Rarity.EPIC));

    private ATItems() {
    }
}
