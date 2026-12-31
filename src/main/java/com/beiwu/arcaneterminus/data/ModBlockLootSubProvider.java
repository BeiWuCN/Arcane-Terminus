package com.beiwu.arcaneterminus.data;

import com.beiwu.arcaneterminus.block.EssentiaJarBlock;
import com.beiwu.arcaneterminus.block.infinituscollector.InfinitusCollectorBlock;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import committee.nova.mods.avaritia.init.registry.ModBlocks;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.functions.CopyBlockState;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import org.jspecify.annotations.NonNull;

public final class ModBlockLootSubProvider extends BlockLootSubProvider {

    private final HolderLookup.Provider lookupProvider;

    public ModBlockLootSubProvider(HolderLookup.Provider lookupProvider) {
        super(Set.of(), FeatureFlags.DEFAULT_FLAGS, lookupProvider);
        this.lookupProvider = lookupProvider;
    }

    @Override
    protected @NonNull Iterable<Block> getKnownBlocks() {
        return ATBlocks.BLOCKS.getEntries().stream().map(holder -> (Block) holder.value()).toList();
    }

    @Override
    protected void generate() {
        add(ATBlocks.NEUTRONIUM_CRUCIBLE.get(), block -> createSingleItemTable(block).apply(
                CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                        .include(ATDataComponents.CRUCIBLE_CONTENTS.get())));
        add(ATBlocks.HALAHALA_URN.get(), block -> createSingleItemTable(block).apply(
                CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                        .include(ATDataComponents.URN_FLUX.get())));
        dropSelf(ATBlocks.NEUTRONIUM_ALEMBIC.get());
        dropSelf(ATBlocks.LIMIT_MATRIX.get());
        dropSelf(ATBlocks.DEVOURER_CHEST.get());
        dropSelf(ATBlocks.ERUDITE_MATRIX.get());
        dropOther(ATBlocks.MYRIAD_THAUMATORIUM.get(), ATBlocks.LIMIT_ALCHEMICAL_CONSTRUCT.get());
        dropOther(ATBlocks.MYRIAD_THAUMATORIUM_TOP.get(), ATBlocks.LIMIT_ALCHEMICAL_CONSTRUCT.get());
        dropOther(ATBlocks.CONSTRUCT_MASONRY.get(), TTBlocks.ALCHEMICAL_CONSTRUCT.get());
        dropOther(ATBlocks.LIMIT_CONSTRUCT_MASONRY.get(), ATBlocks.LIMIT_ALCHEMICAL_CONSTRUCT.get());
        dropOther(ATBlocks.FRAME_MASONRY.get(), ATBlocks.LIMIT_FRAME.get());
        dropOther(ATBlocks.STELLAR_MASONRY.get(), ModBlocks.neutron.get());
        dropOther(ATBlocks.EMBER_MASONRY.get(), ModBlocks.blaze_cube_block.get());
        add(ATBlocks.NINE_REALMS_FURNACE.get(), noDrop());
        dropSelf(ATBlocks.PRIMORDIAL_STONE.get());
        dropSelf(ATBlocks.PRIMORDIAL_INFUSION_PILLAR.get());
        dropSelf(ATBlocks.INFINITY_CHARGER.get());
        dropSelf(ATBlocks.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY.get());
        dropSelf(ATBlocks.NODE_ANCHOR.get());
        for (var block : getKnownBlocks()) {
            if (block instanceof EssentiaJarBlock) {
                add(block, createSingleItemTable(block).apply(
                        CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)));
            }
        }
        dropSelf(ATBlocks.ORIGIN_JAR.get());
        dropSelf(ATBlocks.IRIDESCENT_WHITE_HOLE.get());
        dropSelf(ATBlocks.LIMIT_FRAME.get());
        dropSelf(ATBlocks.LIMIT_ALCHEMICAL_CONSTRUCT.get());
        add(ATBlocks.INFINITUS_COLLECTOR.get(), block ->
                createSingleItemTable(block).apply(CopyBlockState.copyState(block).copy(InfinitusCollectorBlock.LIT)));
        dropSelf(ATBlocks.INFINITUS_COLLECTOR_COMPACT.get());
        dropSelf(ATBlocks.INFINITUS_COLLECTOR_DENSE.get());
        dropSelf(ATBlocks.INFINITUS_COLLECTOR_ENDLESS.get());
    }

    public HolderLookup.Provider getLookupProvider() {
        return lookupProvider;
    }
}
