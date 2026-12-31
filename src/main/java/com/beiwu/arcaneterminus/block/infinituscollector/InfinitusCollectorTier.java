package com.beiwu.arcaneterminus.block.infinituscollector;

import com.beiwu.arcaneterminus.config.ATServerConfigs;
import com.beiwu.arcaneterminus.registry.ATItems;
import committee.nova.mods.avaritia.init.registry.enums.CollectorTier;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public enum InfinitusCollectorTier {
    DEFAULT("infinitus_collector", CollectorTier.DEFAULT.production_ticks * 81),
    COMPACT("infinitus_collector_compact", DEFAULT.productionTicks / 9),
    DENSE("infinitus_collector_dense", COMPACT.productionTicks / 9),
    ENDLESS("infinitus_collector_endless", DENSE.productionTicks / 9);

    public final int productionTicks;
    public final String name;

    InfinitusCollectorTier(String name, int productionTicks) {
        this.productionTicks = productionTicks;
        this.name = name;
    }

    public int costPerCrystal() {
        return switch (this) {
            case DEFAULT -> ATServerConfigs.COLLECTOR_VIS.getAsInt();
            case COMPACT -> ATServerConfigs.COMPACT_NODE_COST.getAsInt();
            case DENSE -> ATServerConfigs.DENSE_NODE_COST.getAsInt();
            case ENDLESS -> 0;
        };
    }

    public int defaultCost() {
        return switch (this) {
            case DEFAULT, COMPACT -> 100;
            case DENSE -> 10;
            case ENDLESS -> 0;
        };
    }

    public ItemStack createProductionStack() {
        return new ItemStack(ATItems.INFINITUS_CRYSTAL.get());
    }

    public static String formatProgress(int progress, int duration) {
        long hundredths = duration > 0 ? Math.clamp((long) progress * 10000 / duration, 0, 10000) : 0;
        return String.format(Locale.ROOT, "%d.%02d%%", hundredths / 100, hundredths % 100);
    }
}
