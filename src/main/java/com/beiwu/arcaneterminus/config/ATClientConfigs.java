package com.beiwu.arcaneterminus.config;

import com.beiwu.arcaneterminus.network.WhiteHoleSettings;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ATClientConfigs {
    public static final ModConfigSpec.Builder CLIENT = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue WHITE_HOLE_SCALE = CLIENT
            .comment("Visual scale with a redstone block directly below the Iridescent White Hole.",
                    "Applies immediately, including in multiplayer.")
            .defineInRange("white_hole_scale", WhiteHoleSettings.DEFAULT.scale(), 1.0, WhiteHoleSettings.MAX_SCALE);

    public static final ModConfigSpec.IntValue WHITE_HOLE_CLEARANCE = CLIENT
            .comment("Gap in blocks between the top of the Iridescent White Hole block and the bottom of its enlarged shell.",
                    "Applies immediately, including in multiplayer.")
            .defineInRange("white_hole_clearance", WhiteHoleSettings.DEFAULT.clearance(), 0, 256);

    public static final ModConfigSpec.IntValue WHITE_HOLE_VIEW_CHUNKS = CLIENT
            .comment("Horizontal view distance of white holes in loaded chunks, measured from the source chunk.")
            .defineInRange("white_hole_view_chunks", 16, 1, 32);

    public static final ModConfigSpec.BooleanValue WHITE_HOLE_HALO = CLIENT
            .comment("Draw the halo around the Iridescent White Hole.")
            .define("white_hole_halo", true);

    public static final ModConfigSpec.BooleanValue WHITE_HOLE_LIGHT = CLIENT
            .comment("Draw the glow on solid surfaces near white holes.")
            .define("white_hole_light", false);

    public static final ModConfigSpec.BooleanValue NODE_ANCHOR_BUBBLE = CLIENT
            .comment("Draw the bubble around anchored nodes.")
            .define("node_anchor_bubble", true);

    private ATClientConfigs() {
    }
}
