package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.entity.CausalityCollapserPearlEntity;
import com.beiwu.arcaneterminus.entity.ParadoxBlackHoleEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ATEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, ArcaneTerminus.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<CausalityCollapserPearlEntity>> CAUSALITY_COLLAPSER_PEARL =
            register("causality_collapser_pearl",
                    () -> EntityType.Builder.<CausalityCollapserPearlEntity>of(
                                    CausalityCollapserPearlEntity::new, MobCategory.MISC)
                            .sized(0.25F, 0.25F)
                            .clientTrackingRange(4)
                            .updateInterval(10));

    public static final DeferredHolder<EntityType<?>, EntityType<ParadoxBlackHoleEntity>> PARADOX_BLACK_HOLE =
            register("paradox_black_hole",
                    () -> EntityType.Builder.of(ParadoxBlackHoleEntity::new, MobCategory.MISC)
                            .sized(1.0F, 1.0F)
                            .clientTrackingRange(10)
                            .updateInterval(2));

    private ATEntities() {
    }

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(
            String name, Supplier<EntityType.Builder<T>> builderSupplier) {
        return ENTITIES.register(name, () -> builderSupplier.get().build(ArcaneTerminus.identifier(name).toString()));
    }
}
