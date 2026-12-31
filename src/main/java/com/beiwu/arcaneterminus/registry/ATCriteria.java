package com.beiwu.arcaneterminus.registry;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.advancement.InfinityGolemPredicate;
import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.EntitySubPredicate;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ATCriteria {
    public static final DeferredRegister<MapCodec<? extends EntitySubPredicate>> ENTITY_PREDICATES =
            DeferredRegister.create(Registries.ENTITY_SUB_PREDICATE_TYPE, ArcaneTerminus.MODID);
    static {
        ENTITY_PREDICATES.register("infinity_golem", () -> InfinityGolemPredicate.CODEC);
    }

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, ArcaneTerminus.MODID);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> COLLAPSE =
            TRIGGERS.register("collapse", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> RIFT_IMPACT =
            TRIGGERS.register("rift_impact", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> REBOUND =
            TRIGGERS.register("rebound", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> RELEASE =
            TRIGGERS.register("release", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> RESTORE_AURA =
            TRIGGERS.register("restore_aura", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> SPYGLASS_WHITE_HOLE =
            TRIGGERS.register("spyglass_white_hole", PlayerTrigger::new);

    private ATCriteria() {}
}
