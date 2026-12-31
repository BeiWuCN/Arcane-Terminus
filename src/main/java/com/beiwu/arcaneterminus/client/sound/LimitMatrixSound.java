package com.beiwu.arcaneterminus.client.sound;

import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

public final class LimitMatrixSound extends AbstractTickableSoundInstance {
    private final BlockEntityInfusionMatrix matrix;

    public LimitMatrixSound(BlockEntityInfusionMatrix matrix, boolean intro) {
        super(intro ? TTSounds.INFUSERSTART.get() : TTSounds.INFUSER.get(),
                SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.matrix = matrix;
        var center = matrix.getBlockPos().getCenter();
        x = center.x;
        y = center.y;
        z = center.z;
        volume = 0.5F;
        looping = !intro;
    }

    @Override
    public void tick() {
        if (matrix.isRemoved() || matrix.getLevel() != Minecraft.getInstance().level
                || !matrix.isActive() || !matrix.isCrafting()) {
            stop();
        }
    }
}
