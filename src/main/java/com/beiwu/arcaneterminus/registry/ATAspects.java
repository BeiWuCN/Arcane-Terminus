package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.content.aspect.Aspect;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

import java.util.List;
import java.util.Optional;

public final class ATAspects {
    public static final ResourceKey<IAspect> SPATIOTEMPUS = key("spatiotempus");
    public static final ResourceKey<IAspect> COSMOS = key("cosmos");
    public static final ResourceKey<IAspect> INFINITAS = key("infinitas");
    public static final ResourceKey<IAspect> TERMINUS = key("terminus");

    private ATAspects() {
    }

    public static void bootstrap(BootstrapContext<IAspect> ctx) {
        register(ctx, SPATIOTEMPUS, 0x64D8DC, Aspect.CONTRAST_BLEND,
                components(ctx, TTAspects.MOTUS, TTAspects.VACUOS));
        register(ctx, COSMOS, 0xA27BE8, Aspect.CONTRAST_BLEND,
                components(ctx, SPATIOTEMPUS, TTAspects.LUX));
        register(ctx, INFINITAS, 0x1E1E1E, Aspect.DEFAULT_BLEND,
                components(ctx, COSMOS, TTAspects.ORDO));
        register(ctx, TERMINUS, 0xB90000, Aspect.CONTRAST_BLEND,
                components(ctx, TTAspects.VACUOS, INFINITAS));
    }

    private static void register(BootstrapContext<IAspect> ctx, ResourceKey<IAspect> key, int color, int blend,
                                 List<Holder<IAspect>> components) {
        String tag = key.location().getPath();
        ctx.register(key, new Aspect(tag, color, components, Optional.empty(),
                ArcaneTerminus.identifier("textures/aspects/" + tag + ".png"), blend));
    }

    private static List<Holder<IAspect>> components(BootstrapContext<IAspect> ctx,
                                                    ResourceKey<IAspect> first, ResourceKey<IAspect> second) {
        return List.of(ctx.lookup(IAspect.REGISTRY_KEY).getOrThrow(first),
                ctx.lookup(IAspect.REGISTRY_KEY).getOrThrow(second));
    }

    private static ResourceKey<IAspect> key(String tag) {
        return ResourceKey.create(IAspect.REGISTRY_KEY, ArcaneTerminus.identifier(tag));
    }
}
