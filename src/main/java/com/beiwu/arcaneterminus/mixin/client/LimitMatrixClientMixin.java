package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.client.render.MatrixEssentiaFlow;
import com.beiwu.arcaneterminus.client.render.MatrixHalo;
import com.beiwu.arcaneterminus.client.sound.LimitMatrixSound;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionCraftJob;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityInfusionMatrix.class)
public abstract class LimitMatrixClientMixin implements MatrixHalo.Source {
    @Unique private MatrixHalo arcaneTerminus$halo;

    @Override
    public MatrixHalo arcaneTerminus$halo() {
        if (arcaneTerminus$halo == null) arcaneTerminus$halo = new MatrixHalo();
        return arcaneTerminus$halo;
    }

    @Shadow private long craftStartedAt;
    @Shadow private InfusionCraftJob job;
    @Unique private LimitMatrixSound arcaneTerminus$sound;
    @Unique private long arcaneTerminus$soundStart;
    @Unique private int arcaneTerminus$retryTicks;
    @Unique private long arcaneTerminus$pullStartedFor = Long.MIN_VALUE;
    @Unique private long arcaneTerminus$trackedCraft = Long.MIN_VALUE;
    @Unique private int arcaneTerminus$ingredientCount;

    @Inject(method = "addClientSourceFX", at = @At("HEAD"))
    private void arcaneTerminus$onItemPull(BlockPos source, int ticks, CallbackInfo ci) {
        var matrix = (BlockEntityInfusionMatrix) (Object) this;
        if (job != null && matrix.getBlockState().is(ATBlocks.LIMIT_MATRIX.get())) {
            arcaneTerminus$pullStartedFor = craftStartedAt;
        }
    }

    @WrapWithCondition(method = "tickClient", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;playLocalSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"))
    private boolean arcaneTerminus$useLocalSound(Level level, BlockPos pos, SoundEvent sound,
                                                SoundSource source, float volume, float pitch, boolean delay) {
        var matrix = (BlockEntityInfusionMatrix) (Object) this;
        return !matrix.getBlockState().is(ATBlocks.LIMIT_MATRIX.get()) || sound != TTSounds.INFUSERSTART.get();
    }

    @Inject(method = "tickClient", at = @At("TAIL"))
    private void arcaneTerminus$updateEffects(CallbackInfo ci) {
        var matrix = (BlockEntityInfusionMatrix) (Object) this;
        if (!matrix.getBlockState().is(ATBlocks.LIMIT_MATRIX.get())) return;
        arcaneTerminus$halo().tick(matrix.isCrafting(), craftStartedAt, matrix.clientCraftTicks);
        if (job != null && matrix.isActive()) {
            int count = job.ingredients().size();
            if (arcaneTerminus$trackedCraft != craftStartedAt) {
                arcaneTerminus$trackedCraft = craftStartedAt;
                arcaneTerminus$ingredientCount = count;
            }
            // The item effect packet only reaches players within 32 blocks.
            if (count < arcaneTerminus$ingredientCount) arcaneTerminus$pullStartedFor = craftStartedAt;
            MatrixEssentiaFlow.update(matrix, craftStartedAt, job, arcaneTerminus$pullStartedFor == craftStartedAt);
        }
        var client = Minecraft.getInstance();
        var manager = client.getSoundManager();
        boolean playing = matrix.isActive() && matrix.isCrafting() && !matrix.isRemoved()
                && client.level == matrix.getLevel() && client.level != null
                && matrix.getBlockPos().closerToCenterThan(client.gameRenderer.getMainCamera().getPosition(), 16);
        if (!playing || arcaneTerminus$soundStart != craftStartedAt) {
            if (arcaneTerminus$sound != null) manager.stop(arcaneTerminus$sound);
            arcaneTerminus$sound = null;
            arcaneTerminus$retryTicks = 0;
            arcaneTerminus$soundStart = craftStartedAt;
        }
        if (!playing) return;
        if (arcaneTerminus$retryTicks > 0) {
            arcaneTerminus$retryTicks--;
            return;
        }
        if (arcaneTerminus$sound != null && manager.isActive(arcaneTerminus$sound)) return;

        // Let the audio engine finish the intro before looping, even with a resource pack.
        arcaneTerminus$sound = new LimitMatrixSound(matrix, matrix.clientCraftTicks == 1);
        manager.play(arcaneTerminus$sound);
        if (!manager.isActive(arcaneTerminus$sound)) arcaneTerminus$retryTicks = 20;
    }
}
