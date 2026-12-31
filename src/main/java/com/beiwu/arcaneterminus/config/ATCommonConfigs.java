package com.beiwu.arcaneterminus.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ATCommonConfigs {
    public static final ModConfigSpec.Builder COMMON = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue USE_ARCANE_TERMINUS_RECIPES = COMMON
            .define("use_arcane_terminus_recipes", true);

    public static final ModConfigSpec.BooleanValue INFER_EXTERNAL_ASPECTS = COMMON
            .comment("Infer Spacetime or Cosmos from item function, derived aspect totals and variety.",
                    "Explicit aspect mappings take priority. Restart the server after changing this setting.")
            .define("infer_external_aspects", false);

    public ATCommonConfigs() {
    }
}
