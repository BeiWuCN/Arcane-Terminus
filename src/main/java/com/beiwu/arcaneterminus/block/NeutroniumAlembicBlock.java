package com.beiwu.arcaneterminus.block;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaCapabilities;
import com.leclowndu93150.thaumaturge.api.transaction.Transaction;
import com.leclowndu93150.thaumaturge.content.effect.EffectDispatch;
import com.leclowndu93150.thaumaturge.content.essentia.jar.AbstractBlockEntityJar;
import com.leclowndu93150.thaumaturge.content.essentia.jar.BlockEntityJarCreative;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockAlembic;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntityAlembic;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntitySmelter;
import com.leclowndu93150.thaumaturge.registry.TTBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NeutroniumAlembicBlock extends BlockAlembic {
    public static final MapCodec<NeutroniumAlembicBlock> CODEC = simpleCodec(NeutroniumAlembicBlock::new);
    private static final int RANGE = 24;
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 1.5, 2, 14, 14, 14),
            Block.box(5, 0, 5, 11, 16, 11),
            Block.box(3, 13, 7, 13, 15, 9),
            Block.box(7, 13, 3, 9, 15, 13));

    public NeutroniumAlembicBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected MapCodec<NeutroniumAlembicBlock> codec() {
        return CODEC;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(
                type, TTBlockEntities.ALEMBIC.get(), NeutroniumAlembicBlock::transferBatch);
    }

    private static void transferBatch(Level level, BlockPos pos, BlockState state, BlockEntityAlembic alembic) {
        collect(level, pos, alembic);
        if (alembic.amount() > 0 && level instanceof ServerLevel server && (level.getGameTime() + pos.asLong()) % 5 == 0) {
            var aspect = alembic.heldAspect(null);
            if (aspect != null) distribute(server, pos, alembic, aspect);
        }
    }

    private static void distribute(ServerLevel level, BlockPos pos, BlockEntityAlembic alembic, Holder<IAspect> aspect) {
        AbstractBlockEntityJar target = null;
        int bestRank = 3;
        double nearest = Double.MAX_VALUE;
        for (int x = (pos.getX() - RANGE) >> 4; x <= (pos.getX() + RANGE) >> 4; x++) {
            for (int z = (pos.getZ() - RANGE) >> 4; z <= (pos.getZ() + RANGE) >> 4; z++) {
                var chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (var entity : chunk.getBlockEntities().values()) {
                    if (!(entity instanceof AbstractBlockEntityJar jar) || jar instanceof BlockEntityJarCreative
                            || jar.isRemoved() || jar.isBlocked() || jar.amount() >= jar.capacity() || !jar.accepts(aspect)) continue;
                    double distance = pos.distSqr(jar.getBlockPos());
                    if (distance > RANGE * RANGE || jar.amount() > 0 && !aspect.is(jar.aspectKey())) continue;
                    int rank = jar.amount() > 0 ? 0 : jar.aspectFilterKey() != null ? 1 : 2;
                    if (rank < bestRank || rank == bestRank && distance < nearest) {
                        target = jar;
                        nearest = distance;
                        bestRank = rank;
                    }
                }
            }
        }
        if (target == null) return;
        var dest = target.getBlockPos();
        var storage = level.getCapability(EssentiaCapabilities.STORAGE, dest, Direction.UP);
        if (storage == null) return;
        var source = alembic.storage(alembic.connectsOn(Direction.UP) ? Direction.UP : Direction.NORTH);
        int amount = Math.min(alembic.amount(), target.capacity() - target.amount());
        try (var transaction = Transaction.openRoot()) {
            int moved = storage.insert(aspect, amount, transaction);
            if (moved <= 0 || source.extract(aspect, moved, transaction) != moved) return;
            transaction.commit();
        }
        EffectDispatch.spawnEssentiaStream(level, pos.getCenter(), dest.getCenter().add(0, 0.4, 0),
                aspect.value().color(), 0, level.random.nextInt(8), 0.1F, 5, 0.0);
    }

    private static void collect(Level level, BlockPos pos, BlockEntityAlembic alembic) {
        BlockPos.MutableBlockPos below = pos.mutable().move(0, -1, 0);
        while (level.getBlockEntity(below) instanceof BlockEntityAlembic) {
            below.move(0, -1, 0);
        }
        if (!(level.getBlockEntity(below) instanceof BlockEntitySmelter smelter)) {
            return;
        }
        for (var stock : smelter.essentiaStock.entries()) {
            var aspect = stock.aspect();
            int amount = stock.amount();
            if (amount <= 0 || amount > alembic.capacity() - alembic.amount() || !alembic.accepts(aspect)
                    || (alembic.amount() > 0 && !aspect.is(alembic.aspectKey()))) {
                continue;
            }
            // Thaumaturge fill returns the amount it could not insert.
            int inserted = amount - alembic.fill(aspect, amount);
            if (inserted > 0) {
                smelter.takeAspect(aspect, inserted);
                return;
            }
        }
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof BlockEntityAlembic alembic && alembic.amount() > 0) {
            return 1 + (int) (14L * alembic.amount() / alembic.capacity());
        }
        return 0;
    }
}
