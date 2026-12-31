package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.client.particle.BoreSparkleParticle;
import com.leclowndu93150.thaumaturge.client.particle.InfusionCrumbsParticle;
import com.leclowndu93150.thaumaturge.client.particle.SeekerParticle;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SeekerParticle.class)
public abstract class LimitAltarItemParticleMixin {
    @Shadow @Final private int targetEntityId;
    @Shadow private Vec3 target;
    @Unique private boolean arcaneTerminus$extraParticleTick;
    @Unique private BlockPos arcaneTerminus$matrixPos;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$advanceItemPull(CallbackInfo ci) {
        if (arcaneTerminus$extraParticleTick || targetEntityId != SeekerParticle.NO_ENTITY || target == null) return;
        var particle = (SeekerParticle) (Object) this;
        if (!(particle instanceof InfusionCrumbsParticle) && !(particle instanceof BoreSparkleParticle)) return;
        var level = Minecraft.getInstance().level;
        if (level == null) return;

        if (arcaneTerminus$matrixPos == null) {
            // Infusion material particles seek the center one block below the matrix.
            BlockPos candidate = BlockPos.containing(target).above();
            if (!level.getBlockState(candidate).is(ATBlocks.LIMIT_MATRIX.get())) return;
            arcaneTerminus$matrixPos = candidate;
        }
        if (!(level.getBlockEntity(arcaneTerminus$matrixPos) instanceof BlockEntityInfusionMatrix matrix)
                || !matrix.getBlockState().is(ATBlocks.LIMIT_MATRIX.get()) || !matrix.isCrafting()) {
            particle.remove();
            ci.cancel();
            return;
        }

        arcaneTerminus$extraParticleTick = true;
        try {
            for (int step = 0; step < 9 && particle.isAlive(); step++) particle.tick();
        } finally {
            arcaneTerminus$extraParticleTick = false;
        }
        if (!particle.isAlive()) ci.cancel();
    }
}
