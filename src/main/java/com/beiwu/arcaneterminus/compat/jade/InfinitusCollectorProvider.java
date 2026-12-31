package com.beiwu.arcaneterminus.compat.jade;

import com.beiwu.arcaneterminus.block.InfinitusCollectorBlockEntity;
import com.beiwu.arcaneterminus.block.infinituscollector.InfinitusCollectorTier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.NonNull;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

enum InfinitusCollectorProvider implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {
    INSTANCE;


    @Override
    public @NonNull ResourceLocation getUid() {
        return JadeOption.INFINITUS_COLLECTOR.id;
    }

    @Override
    public void appendServerData(@NonNull CompoundTag tag, @NonNull BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof InfinitusCollectorBlockEntity collector)) return;
        tag.putInt("progress", collector.getProgress());
        tag.putInt("production_ticks", collector.getProductionTicks());
        if (!accessor.showDetails()) return;

        var source = collector.sourceInfo();
        if (source == null) return;
        tag.putInt("source_complexity", source.complexity());
        tag.putString("node_type", source.type().getSerializedName());
        if (source.modifier() != null) {
            tag.putString("node_modifier", source.modifier().getSerializedName());
        }
    }

    @Override
    public void appendTooltip(@NonNull ITooltip tooltip, @NonNull BlockAccessor accessor, @NonNull IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (accessor.showDetails() && data.getInt("source_complexity") > 0) {
            appendNodeDetails(tooltip, data);
        }
        int progress = data.getInt("progress");
        int duration = data.getInt("production_ticks");
        if (progress > 0 && duration > 0) {
            tooltip.add(Component.translatable("jade.arcane_terminus.infinitus_collector.progress",
                    InfinitusCollectorTier.formatProgress(progress, duration)));
        }
    }

    private static void appendNodeDetails(ITooltip tooltip, CompoundTag data) {
        String type = data.getString("node_type");
        if (!type.isEmpty() && !"normal".equals(type)) {
            MutableComponent name = Component.translatable("jade.thaumaturge.node.type." + type);
            if (data.contains("node_modifier")) {
                name = Component.translatable("jade.thaumaturge.node.modified",
                        Component.translatable("jade.thaumaturge.node.modifier." + data.getString("node_modifier")), name);
            }
            tooltip.add(name);
        }
        tooltip.add(Component.translatable("jade.arcane_terminus.infinitus_collector.aspect_complexity",
                data.getInt("source_complexity")));
    }
}
