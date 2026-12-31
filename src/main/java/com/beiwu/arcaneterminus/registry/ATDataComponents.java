package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.compat.gauntlet.GauntletTier;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ATDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ArcaneTerminus.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GauntletTier>> GAUNTLET_TIER =
            COMPONENTS.registerComponentType("gauntlet_tier", builder -> builder.persistent(StringRepresentable.fromEnum(GauntletTier::values)));

    public record UrnFlux(long whole, double fraction) {
        public static final Codec<UrnFlux> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.LONG.validate(value -> value >= 0 ? com.mojang.serialization.DataResult.success(value)
                        : com.mojang.serialization.DataResult.error(() -> "Negative urn flux")).fieldOf("whole").forGetter(UrnFlux::whole),
                Codec.doubleRange(0, Math.nextDown(1.0)).fieldOf("fraction").forGetter(UrnFlux::fraction)
        ).apply(instance, UrnFlux::new));
    }

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UrnFlux>> URN_FLUX =
            COMPONENTS.registerComponentType("urn_flux", builder -> builder.persistent(UrnFlux.CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AspectList>> CRUCIBLE_CONTENTS =
            COMPONENTS.registerComponentType("crucible_contents", builder -> builder.persistent(AspectList.CODEC)
                    .networkSynchronized(AspectList.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SEAL_JOB =
            COMPONENTS.registerComponentType("seal_job", builder -> builder.persistent(Codec.string(1, 64))
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.stringUtf8(64)));

    private ATDataComponents() {}
}
