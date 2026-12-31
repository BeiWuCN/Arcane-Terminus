package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.content.essentia.jar.AbstractBlockJar;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class EssentiaJarBlock extends AbstractBlockJar {
    private static final MapCodec<EssentiaJarBlock> CODEC = simpleCodec(EssentiaJarBlock::new);

    public EssentiaJarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<EssentiaJarBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntityType<EssentiaJarBlockEntity> jarType() {
        return ATBlockEntities.ESSENTIA_JAR.get();
    }

    @Override
    public int jarCapacity() {
        if (this == ATBlocks.INFINITY_JAR.get()) return 256_000_000;
        if (this == ATBlocks.NEUTRONIUM_JAR.get()) return 16_000;
        return 4_000;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof EssentiaJarBlockEntity jar) || jar.amount() == 0) return 0;
        return 1 + (int) (jar.amount() * 14L / jarCapacity());
    }
}
