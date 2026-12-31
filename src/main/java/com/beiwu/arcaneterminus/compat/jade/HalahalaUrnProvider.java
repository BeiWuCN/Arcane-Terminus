package com.beiwu.arcaneterminus.compat.jade;

import com.beiwu.arcaneterminus.block.HalahalaUrnBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.NonNull;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.math.BigDecimal;
import java.math.RoundingMode;

public enum HalahalaUrnProvider implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {
    INSTANCE;

    private static final String KEY = "jade.arcane_terminus.halahala_urn.";

    @Override
    public @NonNull ResourceLocation getUid() {
        return JadeOption.HALAHALA_URN.id;
    }

    @Override
    public void appendServerData(@NonNull CompoundTag tag, @NonNull BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof HalahalaUrnBlockEntity urn)) return;
        var flux = urn.storedFlux();
        tag.putBoolean("urn_running", urn.isRunning());
        tag.putLong("urn_flux", flux.whole());
        tag.putDouble("urn_fraction", flux.fraction());
        tag.putInt("urn_pending", urn.pendingSeeds());
    }

    @Override
    public void appendTooltip(@NonNull ITooltip tooltip, @NonNull BlockAccessor accessor, @NonNull IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains("urn_flux")) return;
        long whole = data.getLong("urn_flux");
        var flux = BigDecimal.valueOf(whole).add(BigDecimal.valueOf(data.getDouble("urn_fraction")))
                .setScale(3, RoundingMode.DOWN).stripTrailingZeros();
        String status = data.getBoolean("urn_running") ? "running" : "stopped";
        tooltip.add(Component.translatable(KEY + status, flux.toPlainString()));
        if (!accessor.showDetails()) return;
        int pending = data.getInt("urn_pending");
        if (pending > 0) {
            tooltip.add(Component.translatable(KEY + "pending", pending));
        }
    }
}
