package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.leclowndu93150.thaumaturge.content.essentia.jar.AbstractBlockEntityJar;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public final class EssentiaJarBlockEntity extends AbstractBlockEntityJar {
    public EssentiaJarBlockEntity(BlockPos pos, BlockState state) {
        super(ATBlockEntities.ESSENTIA_JAR.get(), pos, state);
    }
}
