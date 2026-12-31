package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.block.EssentiaJarBlock;
import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.CosmicNeutroniumEssentiaSmelteryBlock;
import com.beiwu.arcaneterminus.block.DevourerChestBlock;
import com.beiwu.arcaneterminus.block.EruditeMatrixBlock;
import com.beiwu.arcaneterminus.block.HalahalaUrnBlock;
import com.beiwu.arcaneterminus.block.InfinityChargerBlock;
import com.beiwu.arcaneterminus.block.IridescentWhiteHoleBlock;
import com.beiwu.arcaneterminus.block.MyriadThaumatoriumBlock;
import com.beiwu.arcaneterminus.block.NeutroniumAlembicBlock;
import com.beiwu.arcaneterminus.block.NeutroniumCrucibleBlock;
import com.beiwu.arcaneterminus.block.NineRealmsFurnaceBlock;
import com.beiwu.arcaneterminus.block.FurnaceWallBlock;
import com.beiwu.arcaneterminus.block.NodeAnchorBlock;
import com.beiwu.arcaneterminus.block.OriginJarBlock;
import com.beiwu.arcaneterminus.block.infinituscollector.InfinitusCollectorBlock;
import com.beiwu.arcaneterminus.block.infinituscollector.InfinitusCollectorTier;
import com.leclowndu93150.thaumaturge.content.infusion.BlockInfusionMatrix;
import com.leclowndu93150.thaumaturge.content.infusion.BlockPillar;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ATBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ArcaneTerminus.MODID);
    public static final DeferredBlock<DevourerChestBlock> DEVOURER_CHEST = BLOCKS.registerBlock(
            "devourer_chest", DevourerChestBlock::new, metal().noOcclusion());
    public static final DeferredBlock<EruditeMatrixBlock> ERUDITE_MATRIX = BLOCKS.registerBlock(
            "erudite_matrix", EruditeMatrixBlock::new, metal().noOcclusion());
    public static final DeferredBlock<MyriadThaumatoriumBlock> MYRIAD_THAUMATORIUM = BLOCKS.registerBlock(
            "myriad_thaumatorium", MyriadThaumatoriumBlock::new, metal().noOcclusion().lightLevel(s -> 8));
    public static final DeferredBlock<MyriadThaumatoriumBlock> MYRIAD_THAUMATORIUM_TOP = BLOCKS.registerBlock(
            "myriad_thaumatorium_top", MyriadThaumatoriumBlock::new, metal().noOcclusion());
    public static final DeferredBlock<NineRealmsFurnaceBlock> NINE_REALMS_FURNACE = BLOCKS.registerBlock(
            "nine_realms_furnace", NineRealmsFurnaceBlock::new, metal().noOcclusion().lightLevel(s -> 15));
    public static final DeferredBlock<FurnaceWallBlock> STELLAR_MASONRY = BLOCKS.registerBlock(
            "stellar_masonry", FurnaceWallBlock::new, metal());
    public static final DeferredBlock<FurnaceWallBlock> CONSTRUCT_MASONRY = BLOCKS.registerBlock(
            "construct_masonry", FurnaceWallBlock::new, metal());
    public static final DeferredBlock<FurnaceWallBlock> LIMIT_CONSTRUCT_MASONRY = BLOCKS.registerBlock(
            "limit_construct_masonry", FurnaceWallBlock::new, metal());
    public static final DeferredBlock<FurnaceWallBlock> FRAME_MASONRY = BLOCKS.registerBlock(
            "frame_masonry", FurnaceWallBlock::new, metal());
    public static final DeferredBlock<FurnaceWallBlock> EMBER_MASONRY = BLOCKS.registerBlock(
            "ember_masonry", FurnaceWallBlock::new, metal().lightLevel(s -> 9));

    private static Block.Properties metal() {
        return Block.Properties.of().mapColor(MapColor.METAL).strength(5, 30).sound(SoundType.METAL)
                .pushReaction(PushReaction.BLOCK).requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<IridescentWhiteHoleBlock> IRIDESCENT_WHITE_HOLE = BLOCKS.registerBlock(
            "iridescent_white_hole", IridescentWhiteHoleBlock::new,
            Block.Properties.of().dynamicShape().mapColor(MapColor.SNOW).strength(50.0F, 3_600_000.0F)
                    .lightLevel(state -> 12).noOcclusion().pushReaction(PushReaction.BLOCK));
    public static final DeferredBlock<Block> LIMIT_ALCHEMICAL_CONSTRUCT = BLOCKS.registerSimpleBlock("limit_alchemical_construct");
    public static final DeferredBlock<Block> HALAHALA_URN = BLOCKS.registerBlock(
            "halahala_urn", HalahalaUrnBlock::new,
            Block.Properties.of().mapColor(MapColor.QUARTZ).strength(2.0F).noOcclusion());

    public static final DeferredBlock<NeutroniumCrucibleBlock> NEUTRONIUM_CRUCIBLE = BLOCKS.registerBlock(
            "neutronium_crucible", NeutroniumCrucibleBlock::new,
            Block.Properties.of().mapColor(MapColor.METAL).strength(4.0F, 20.0F)
                    .sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops()
                    .pushReaction(PushReaction.BLOCK));

    public static final DeferredBlock<NeutroniumAlembicBlock> NEUTRONIUM_ALEMBIC = BLOCKS.registerBlock(
            "neutronium_alembic", NeutroniumAlembicBlock::new,
            Block.Properties.of().mapColor(MapColor.METAL).strength(4.0F, 20.0F)
                    .sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops());

    public static final DeferredBlock<BlockInfusionMatrix> LIMIT_MATRIX =
            BLOCKS.registerBlock("limit_matrix",
                    BlockInfusionMatrix::new,
                    Block.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 30.0F)
                            .sound(SoundType.METAL).lightLevel(state -> 15).noOcclusion().requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> PRIMORDIAL_STONE = BLOCKS.registerSimpleBlock(
            "primordial_stone", Block.Properties.of().mapColor(MapColor.METAL)
                    .strength(5.0F, 30.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final DeferredBlock<BlockPillar> PRIMORDIAL_INFUSION_PILLAR = BLOCKS.registerBlock(
            "primordial_infusion_pillar", BlockPillar::new,
            Block.Properties.of().mapColor(MapColor.STONE).strength(2.0F, 17.5F)
                    .sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> LIMIT_FRAME = BLOCKS.registerSimpleBlock("limit_frame");
    public static final DeferredBlock<InfinityChargerBlock> INFINITY_CHARGER = BLOCKS.registerBlock(
            "infinity_charger",
            InfinityChargerBlock::new,
            Block.Properties.of().mapColor(MapColor.METAL)
                    .strength(1.5F, 10.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK));

    public static final DeferredBlock<CosmicNeutroniumEssentiaSmelteryBlock> COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY = BLOCKS.registerBlock(
            "cosmic_neutronium_essentia_smeltery",
            CosmicNeutroniumEssentiaSmelteryBlock::new,
            Block.Properties.of().mapColor(MapColor.METAL)
                    .strength(1.5F, 10.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK));

    public static final DeferredBlock<NodeAnchorBlock> NODE_ANCHOR = BLOCKS.registerBlock(
            "node_anchor",
            NodeAnchorBlock::new,
            Block.Properties.of().mapColor(MapColor.METAL)
                    .strength(1.5F, 10.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK));

    public static final DeferredBlock<EssentiaJarBlock> CRYSTAL_MATRIX_JAR = jar("crystal_matrix_jar");
    public static final DeferredBlock<EssentiaJarBlock> NEUTRONIUM_JAR = jar("neutronium_jar");
    public static final DeferredBlock<EssentiaJarBlock> INFINITY_JAR = jar("infinity_jar");

    private static DeferredBlock<EssentiaJarBlock> jar(String name) {
        return BLOCKS.registerBlock(name, EssentiaJarBlock::new, Block.Properties.of().mapColor(MapColor.COLOR_CYAN)
                .strength(1.5F, 10.0F).sound(SoundType.GLASS).noOcclusion().pushReaction(PushReaction.BLOCK));
    }

    public static final DeferredBlock<OriginJarBlock> ORIGIN_JAR = BLOCKS.registerBlock(
            "origin_jar",
            OriginJarBlock::new,
            Block.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .strength(1.5F, 10.0F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK));

    public static final DeferredBlock<InfinitusCollectorBlock> INFINITUS_COLLECTOR =
            registerCollector(InfinitusCollectorTier.DEFAULT);
    public static final DeferredBlock<InfinitusCollectorBlock> INFINITUS_COLLECTOR_COMPACT =
            registerCollector(InfinitusCollectorTier.COMPACT);
    public static final DeferredBlock<InfinitusCollectorBlock> INFINITUS_COLLECTOR_DENSE =
            registerCollector(InfinitusCollectorTier.DENSE);
    public static final DeferredBlock<InfinitusCollectorBlock> INFINITUS_COLLECTOR_ENDLESS =
            registerCollector(InfinitusCollectorTier.ENDLESS);

    private static DeferredBlock<InfinitusCollectorBlock> registerCollector(InfinitusCollectorTier tier) {
        return BLOCKS.registerBlock(tier.name, props -> new InfinitusCollectorBlock(props, tier),
                Block.Properties.of().mapColor(MapColor.METAL)
                        .strength(1.5F, 10.0F)
                        .sound(SoundType.METAL)
                        .lightLevel(state -> state.getValue(InfinitusCollectorBlock.LIT) ? 7 : 0)
                        .noOcclusion()
                        .pushReaction(PushReaction.BLOCK)
        );
    }
}
