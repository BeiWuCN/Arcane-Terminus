package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.aspect.AdditionalItemAspects;
import com.beiwu.arcaneterminus.config.ATCommonConfigs;
import com.leclowndu93150.thaumaturge.content.aspect.AspectIndexFingerprint;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.TreeMap;

@Mixin(AspectIndexFingerprint.class)
public abstract class AspectIndexFingerprintMixin {
    // Caster's Gauntlet can return early from its own RETURN injection.
    @ModifyExpressionValue(method = "compute", at = @At(value = "NEW",
            target = "com/leclowndu93150/thaumaturge/content/aspect/AspectIndexFingerprint"))
    private static AspectIndexFingerprint arcaneTerminus$includeAspectRules(AspectIndexFingerprint fingerprint) {
        var sections = new TreeMap<>(fingerprint.sections());
        String rules = "3-" + AdditionalItemAspects.fingerprint()
                + (ATCommonConfigs.INFER_EXTERNAL_ASPECTS.get() ? "-inference-v2" : "");
        sections.put("arcane_terminus_rules", rules);
        return new AspectIndexFingerprint(fingerprint.digest() + "-arcane-terminus-" + rules, Map.copyOf(sections));
    }
}
