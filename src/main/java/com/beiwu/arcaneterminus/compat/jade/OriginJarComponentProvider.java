package com.beiwu.arcaneterminus.compat.jade;

import com.beiwu.arcaneterminus.client.IngotPalette;
import com.beiwu.arcaneterminus.block.OriginJarBlockEntity;
import com.leclowndu93150.thaumaturge.api.aspect.AspectComponents;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import org.jspecify.annotations.NonNull;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

enum OriginJarComponentProvider implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {
    INSTANCE;

    private static final String REQUEST = "origin_jar_request";
    private static final String ESSENTIA_SET = "Aₑₛₛₑₙₜᵢₐ";
    private static final int CYCLE_MS = 4800;

    @Override
    public @NonNull ResourceLocation getUid() {
        return JadeOption.ORIGIN_JAR.id;
    }

    @Override
    public void appendServerData(@NonNull CompoundTag tag, @NonNull BlockAccessor accessor) {
        if (!accessor.showDetails() || !(accessor.getBlockEntity() instanceof OriginJarBlockEntity jar)) return;
        var requested = jar.requestedAspect();
        if (requested != null) {
            requested.unwrapKey().ifPresent(key -> tag.putString(REQUEST, key.location().toString()));
        }
    }

    @Override
    public void appendTooltip(@NonNull ITooltip tooltip, @NonNull BlockAccessor accessor, @NonNull IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof OriginJarBlockEntity jar)) return;
        tooltip.add(supplyFormula());
        if (!accessor.showDetails()) return;

        tooltip.add(Component.translatable("jade.arcane_terminus.origin_jar.contents", jar.getAspects().size()));
        var data = accessor.getServerData();
        var id = data.contains(REQUEST) ? ResourceLocation.tryParse(data.getString(REQUEST)) : null;
        var registry = accessor.getLevel().registryAccess().registryOrThrow(IAspect.REGISTRY_KEY);
        var requested = id == null ? null : registry.getHolder(id).orElse(null);
        tooltip.add(requested == null
                ? Component.translatable("jade.arcane_terminus.origin_jar.connection")
                : Component.translatable("jade.arcane_terminus.origin_jar.request", AspectComponents.name(requested)));
    }

    private static Component supplyFormula() {
        double phase = (Util.getMillis() % CYCLE_MS) / (double) CYCLE_MS;
        var alpha = Component.literal("α").withStyle(ChatFormatting.YELLOW);
        var essentia = Component.empty();
        for (int i = 0; i < ESSENTIA_SET.length(); i++) {
            double offset = (double) i / ESSENTIA_SET.length();
            float mix = (float) (0.5 + 0.5 * Math.cos(Math.TAU * (phase - offset)));
            int color = FastColor.ARGB32.lerp(mix, 0x6DE6EF, 0xBEA1FF);
            essentia.append(Component.literal(ESSENTIA_SET.substring(i, i + 1)).withColor(color));
        }

        int color = IngotPalette.color(phase);
        var infinity = Component.literal("∞").withColor(color);
        return Component.translatable("jade.arcane_terminus.origin_jar.supply", alpha, essentia, infinity)
                .withColor(0xDFE4EF);
    }
}
