package com.beiwu.arcaneterminus.mixin.client;

import com.leclowndu93150.thaumaturge.client.effect.instance.EssentiaStreamInstance;
import com.leclowndu93150.thaumaturge.client.effect.manager.EssentiaStreamManager;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EssentiaStreamManager.class)
public interface EssentiaStreamManagerAccessor {
    @Invoker("routed")
    static EssentiaStreamInstance arcaneTerminus$route(ClientLevel level, Vec3 from, Vec3 to,
                                                       int color, int seed, float scale, int extend, double drift) {
        throw new AssertionError();
    }
}
