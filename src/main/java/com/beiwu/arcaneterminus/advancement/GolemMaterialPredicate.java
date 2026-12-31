package com.beiwu.arcaneterminus.advancement;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.content.golem.GolemProperties;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTGolemParts;
import net.minecraft.advancements.critereon.ItemSubPredicate;
import net.minecraft.advancements.critereon.SingleComponentItemPredicate;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public record GolemMaterialPredicate(ResourceLocation material) implements SingleComponentItemPredicate<GolemProperties> {
    public static final DeferredRegister<ItemSubPredicate.Type<?>> TYPES =
            DeferredRegister.create(Registries.ITEM_SUB_PREDICATE_TYPE, ArcaneTerminus.MODID);
    public static final DeferredHolder<ItemSubPredicate.Type<?>, ItemSubPredicate.Type<GolemMaterialPredicate>> TYPE =
            TYPES.register("golem_material", () -> new ItemSubPredicate.Type<>(
                    ResourceLocation.CODEC.xmap(GolemMaterialPredicate::new, GolemMaterialPredicate::material)));

    @Override
    public DataComponentType<GolemProperties> componentType() {
        return TTDataComponents.GOLEM_PROPERTIES.get();
    }

    @Override
    public boolean matches(ItemStack stack, GolemProperties build) {
        return material.equals(TTGolemParts.materials().getKey(build.material()));
    }
}
