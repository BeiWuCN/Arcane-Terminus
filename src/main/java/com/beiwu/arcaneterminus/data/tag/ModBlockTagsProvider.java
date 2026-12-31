package com.beiwu.arcaneterminus.data.tag;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public final class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, ArcaneTerminus.MODID, null);
    }

    protected void addTags(HolderLookup.@NonNull Provider provider) {
        tag(BlockTags.NEEDS_DIAMOND_TOOL).add(ATBlocks.IRIDESCENT_WHITE_HOLE.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                ATBlocks.IRIDESCENT_WHITE_HOLE.get(),
                ATBlocks.NEUTRONIUM_CRUCIBLE.get(),
                ATBlocks.NEUTRONIUM_ALEMBIC.get(),
                ATBlocks.LIMIT_MATRIX.get(),
                ATBlocks.PRIMORDIAL_STONE.get(),
                ATBlocks.PRIMORDIAL_INFUSION_PILLAR.get(),
                ATBlocks.INFINITY_CHARGER.get(),
                ATBlocks.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY.get(),
                ATBlocks.INFINITUS_COLLECTOR.get(),
                ATBlocks.INFINITUS_COLLECTOR_COMPACT.get(),
                ATBlocks.INFINITUS_COLLECTOR_DENSE.get(),
                ATBlocks.INFINITUS_COLLECTOR_ENDLESS.get(),
                ATBlocks.NODE_ANCHOR.get(),
                ATBlocks.DEVOURER_CHEST.get(),
                ATBlocks.CRYSTAL_MATRIX_JAR.get(),
                ATBlocks.NEUTRONIUM_JAR.get(),
                ATBlocks.INFINITY_JAR.get(),
                ATBlocks.ERUDITE_MATRIX.get(),
                ATBlocks.MYRIAD_THAUMATORIUM.get(),
                ATBlocks.MYRIAD_THAUMATORIUM_TOP.get(),
                ATBlocks.NINE_REALMS_FURNACE.get(),
                ATBlocks.STELLAR_MASONRY.get(),
                ATBlocks.CONSTRUCT_MASONRY.get(),
                ATBlocks.LIMIT_CONSTRUCT_MASONRY.get(),
                ATBlocks.FRAME_MASONRY.get(),
                ATBlocks.EMBER_MASONRY.get(),
                ATBlocks.LIMIT_FRAME.get(),
                ATBlocks.LIMIT_ALCHEMICAL_CONSTRUCT.get());
    }

    @Override
    public @NonNull String getName() {
        return "Arcane Terminus Block Tags";
    }
}
