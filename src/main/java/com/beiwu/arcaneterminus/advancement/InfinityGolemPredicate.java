package com.beiwu.arcaneterminus.advancement;

import com.beiwu.arcaneterminus.registry.ATGolems;
import com.leclowndu93150.thaumaturge.content.golem.EntityThaumaturgeGolem;
import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.critereon.EntitySubPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public enum InfinityGolemPredicate implements EntitySubPredicate {
    INSTANCE;

    public static final MapCodec<InfinityGolemPredicate> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<InfinityGolemPredicate> codec() {
        return CODEC;
    }

    @Override
    public boolean matches(Entity entity, ServerLevel level, Vec3 origin) {
        return entity instanceof EntityThaumaturgeGolem golem && golem.isAlive()
                && golem.properties().material() == ATGolems.INFINITY.get();
    }
}
