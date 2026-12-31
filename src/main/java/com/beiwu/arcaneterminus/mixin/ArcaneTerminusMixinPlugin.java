package com.beiwu.arcaneterminus.mixin;

import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class ArcaneTerminusMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return switch (mixinClassName) {
            case "com.beiwu.arcaneterminus.mixin.JadeAlembicCapacityMixin" -> isLoaded("jade");
            case "com.beiwu.arcaneterminus.mixin.client.MultiblockCategoryMixin" -> isLoaded("jei");
            case "com.beiwu.arcaneterminus.mixin.GauntletCastingMixin",
                 "com.beiwu.arcaneterminus.mixin.client.GauntletModelMixin",
                 "com.beiwu.arcaneterminus.mixin.client.GauntletTintMixin" -> isLoaded("casters_gauntlet");
            default -> true;
        };
    }

    private static boolean isLoaded(String modId) {
        return LoadingModList.get().getModFileById(modId) != null;
    }

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return List.of();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
