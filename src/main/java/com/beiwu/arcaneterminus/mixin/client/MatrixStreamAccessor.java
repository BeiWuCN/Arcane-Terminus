package com.beiwu.arcaneterminus.mixin.client;

import com.leclowndu93150.thaumaturge.client.effect.instance.StreamInstance;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(StreamInstance.class)
public interface MatrixStreamAccessor {
    @Invoker("position")
    Vec3 arcaneTerminus$position();

    @Accessor("trail")
    List<StreamInstance.TrailPoint> arcaneTerminus$trail();

    @Accessor("radiusBase")
    float arcaneTerminus$radiusBase();

    @Accessor("age")
    void arcaneTerminus$age(int age);
}
