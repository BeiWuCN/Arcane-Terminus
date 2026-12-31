package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.config.ATCommonConfigs;
import com.beiwu.arcaneterminus.registry.ATAspects;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.leclowndu93150.thaumaturge.content.aspect.AspectIndexBuilder$RecursiveIndex")
public abstract class DerivedItemAspectsMixin {
    @Shadow @Final private HolderLookup.Provider registries;

    @ModifyExpressionValue(method = "explore",
            at = @At(value = "INVOKE",
                    target = "Lcom/leclowndu93150/thaumaturge/api/aspect/AspectList;merge(Lcom/leclowndu93150/thaumaturge/api/aspect/AspectList;)Lcom/leclowndu93150/thaumaturge/api/aspect/AspectList;"))
    private AspectList arcaneTerminus$restrictDerivedAspects(AspectList combined, Item item) {
        var aspects = registries.lookupOrThrow(IAspect.REGISTRY_KEY);
        // Explicit data-map entries bypass recipe derivation and keep their authored values.
        AspectList derived = combined
                .without(aspects.getOrThrow(ATAspects.INFINITAS))
                .without(aspects.getOrThrow(ATAspects.TERMINUS));
        if (!ATCommonConfigs.INFER_EXTERNAL_ASPECTS.get()) {
            return derived;
        }

        var id = BuiltInRegistries.ITEM.getKey(item);
        if (id.getNamespace().equals("minecraft") || id.getNamespace().equals(ArcaneTerminus.MODID)) {
            return derived;
        }
        String path = id.getPath();
        int base = switch (path) {
            case "star_chart", "star_map" -> 1;
            case "celestial_chart", "teleportation_core", "dimensional_anchor" -> 2;
            case "teleporter", "planetarium", "time_manipulator" -> 3;
            case "dimensional_teleporter", "time_machine" -> 4;
            default -> 0;
        };
        if (base == 0) return derived;

        var hint = switch (path) {
            case "star_chart", "star_map", "celestial_chart", "planetarium" -> ATAspects.COSMOS;
            default -> ATAspects.SPATIOTEMPUS;
        };
        if (derived.amountOf(hint, registries) > 0) return derived;

        int materialBonus = Math.clamp(derived.totalAmount() / 16, 0, 3);
        int varietyBonus = derived.size() >= 4 ? 1 : 0;
        return derived.add(aspects.getOrThrow(hint), base + materialBonus + varietyBonus);
    }
}
