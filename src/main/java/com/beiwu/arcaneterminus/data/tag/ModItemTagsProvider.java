package com.beiwu.arcaneterminus.data.tag;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.beiwu.arcaneterminus.registry.ATTags;
import com.leclowndu93150.thaumaturge.registry.TTItemTags;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import committee.nova.mods.avaritia.init.registry.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public final class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, java.util.concurrent.CompletableFuture.completedFuture(net.minecraft.data.tags.TagsProvider.TagLookup.empty()), ArcaneTerminus.MODID, null);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider provider) {
        tag(ModTags.IMMORTAL_ITEM).add(
                ATItems.EXTREMELY_PRIMORDIAL_PEARL.get(),
                ATItems.AKASHIC_RECORDS.get(),
                ATItems.CRYSTAL_MATRIX_WAND_CAP.get(),
                ATItems.INFINITY_WAND_CAP.get(),
                ATItems.NEUTRONIUM_WAND_ROD.get(),
                ATItems.ARCANE_SINGULARITY_FOCUS.get(),
                ATItems.INFINITY_SCRIBING_TOOLS.get(),
                ATItems.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY.get()
        );

        tag(ATTags.CURIOSITIES).add(
                TTItems.CURIO_ARCANE.get(),
                TTItems.CURIO_PRESERVED.get(),
                TTItems.CURIO_ANCIENT.get(),
                TTItems.CURIO_ELDRITCH.get(),
                TTItems.CURIO_KNOWLEDGE.get(),
                TTItems.CURIO_TWISTED.get(),
                TTItems.CURIO_RITES.get(),
                TTItems.PECH_WAND.get());

        tag(TTItemTags.SCRIBING_TOOLS)
                .add(ATItems.INFINITY_SCRIBING_TOOLS.get());

    }

    @Override
    public @NonNull String getName() {
        return "Arcane Terminus Item Tags";
    }
}
