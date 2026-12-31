package com.beiwu.arcaneterminus.client.model;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.compat.gauntlet.GauntletTier;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.EnumMap;

public final class GauntletModels {
    private static final EnumMap<GauntletTier, ModelResourceLocation> MODELS = new EnumMap<>(GauntletTier.class);

    private GauntletModels() {}

    public static void register(ModelEvent.RegisterAdditional event) {
        if (!ModList.get().isLoaded(GauntletTier.MOD)) return;
        for (var tier : GauntletTier.values()) {
            var id = ArcaneTerminus.identifier("custom/" + tier.getSerializedName() + "_gauntlet");
            MODELS.put(tier, ModelResourceLocation.standalone(id));
            event.register(location(tier));
        }
    }

    public static ModelResourceLocation location(GauntletTier tier) {
        return MODELS.get(tier);
    }
}
