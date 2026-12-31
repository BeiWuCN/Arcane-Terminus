package com.beiwu.arcaneterminus.data;

import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.api.spell.FocusTier;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.concurrent.CompletableFuture;

public final class SingularityFocusTierProvider extends DataMapProvider {
    private static final FocusTier GREATER = new FocusTier(75, 14, 4, 4);
    private static final int MULTIPLIER = 256;

    public SingularityFocusTierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        builder(FocusTier.DATA_MAP).add(ATItems.ARCANE_SINGULARITY_FOCUS, new FocusTier(
                GREATER.complexity() * MULTIPLIER, GREATER.depth() * MULTIPLIER,
                GREATER.branches() * MULTIPLIER, GREATER.repeats() * MULTIPLIER), false);
    }

    @Override
    public String getName() {
        return "Arcane Terminus focus tier";
    }
}
