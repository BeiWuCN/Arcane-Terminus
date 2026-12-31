package com.beiwu.arcaneterminus.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class
ATServerConfigs {
    public static final int MAX_CRYSTAL_COST = 1000;
    private static final ModConfigSpec.Builder SERVER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue COLLECTOR_SPEED = SERVER
            .comment("Collector Speed. Production speed for all tiers, in percent. Node bonuses still apply. Applies immediately.")
            .defineInRange("collector_speed", 100, 10, 1600);

    public static final ModConfigSpec.IntValue COLLECTOR_VIS = SERVER
            .comment("Basic Collector Vis Cost. Local vis consumed per Infinitus Crystal. Applies to the next crystal.")
            .defineInRange("collector_vis", 100, 1, MAX_CRYSTAL_COST);

    public static final ModConfigSpec.IntValue COMPACT_NODE_COST = SERVER
            .comment("Dense Collector Aspect Cost. Total node aspects consumed per Infinitus Crystal. Applies to the next crystal.")
            .defineInRange("compact_node_cost", 100, 1, MAX_CRYSTAL_COST);

    public static final ModConfigSpec.IntValue DENSE_NODE_COST = SERVER
            .comment("Denser Collector Aspect Cost. Total node aspects consumed per Infinitus Crystal. Applies to the next crystal.")
            .defineInRange("dense_node_cost", 10, 1, MAX_CRYSTAL_COST);

    public static final ModConfigSpec.IntValue URN_INTERVAL = SERVER
            .comment("Urn Pulse Interval. Game ticks between flux absorption pulses. Applies immediately.")
            .defineInRange("urn_interval", 5, 1, 200);

    public static final ModConfigSpec.IntValue URN_FLUX_PER_SEED = SERVER
            .comment("Flux per Void Seed. Flux spent to produce one Void Seed. Applies immediately.")
            .defineInRange("urn_flux_per_seed", 50, 1, 550);

    public static final ModConfigSpec.IntValue URN_RANGE = SERVER
            .comment("Urn Range. Maximum chunk radius used for flux absorption and cleansing. The server simulation distance is the effective upper limit. Applies immediately.")
            .defineInRange("urn_range", 8, 1, 32);

    public static final ModConfigSpec.IntValue SMELTERY_BATCH = SERVER
            .comment("Smeltery Batch Size. Maximum items smelted per tick. Applies immediately.")
            .defineInRange("smeltery_batch", 99, 1, 99);

    public static final ModConfigSpec.IntValue SMELTERY_TRANSFER = SERVER
            .comment("Smeltery Output Rate. Maximum essentia transferred per outlet per tick. Applies immediately.")
            .defineInRange("smeltery_transfer", 1, 1, 64);

    public static final ModConfigSpec.IntValue ORIGIN_JAR_EXPLOSION_POWER = SERVER
            .defineInRange("origin_jar_explosion_power", 16, 1, 64);

    public static final ModConfigSpec.IntValue ORIGIN_JAR_BLAST_RADIUS = SERVER
            .defineInRange("origin_jar_blast_radius", 96, 16, 256);

    public static final ModConfigSpec.IntValue ORIGIN_JAR_BLAST_FRINGE = SERVER
            .defineInRange("origin_jar_blast_fringe", 32, 0, 128);

    public static final ModConfigSpec.DoubleValue ORIGIN_JAR_ENTITY_DAMAGE = SERVER
            .defineInRange("origin_jar_entity_damage", 1.0E8, 1.0, 1.0E12);

    public static final ModConfigSpec.BooleanValue ORIGIN_JAR_RESPECT_CLAIMS = SERVER
            .define("origin_jar_respect_claims", true);

    public static final ModConfigSpec SPEC = SERVER.build();

    private ATServerConfigs() {}
}
