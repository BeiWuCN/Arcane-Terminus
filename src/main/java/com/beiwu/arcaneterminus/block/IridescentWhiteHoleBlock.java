package com.beiwu.arcaneterminus.block;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.util.function.BiConsumer;

public final class IridescentWhiteHoleBlock extends BaseEntityBlock {
    private static final MapCodec<IridescentWhiteHoleBlock> CODEC = simpleCodec(IridescentWhiteHoleBlock::new);
    private static final VoxelShape CORE = Shapes.box(-1, -1, -1, 2, 2, 2);
    private static final ThreadLocal<PlayerRemoval> PLAYER_REMOVAL = new ThreadLocal<>();

    private record PlayerRemoval(Level level, BlockPos pos) {}

    public IridescentWhiteHoleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<IridescentWhiteHoleBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CORE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext collision && IridescentWhiteHoleBlockEntity.immune(collision.getEntity())) {
            return Shapes.empty();
        }
        return CORE;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player player && level.getBlockEntity(pos) instanceof IridescentWhiteHoleBlockEntity hole) {
            hole.assignOwner(player);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IridescentWhiteHoleBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                 BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ATBlockEntities.IRIDESCENT_WHITE_HOLE.get(),
                IridescentWhiteHoleBlockEntity::repelEntities);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        int divisor = player.getMainHandItem().isCorrectToolForDrops(state) ? 30 : 100;
        return player.getDigSpeed(state, pos) / state.getDestroySpeed(level, pos) / divisor;
    }

    @Override
    public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return false;
    }

    @Override
    protected void onExplosionHit(BlockState state, Level level, BlockPos pos, Explosion explosion,
                                  BiConsumer<ItemStack, BlockPos> dropConsumer) {
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                       boolean willHarvest, FluidState fluid) {
        if (level.isClientSide) {
            return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
        }
        if (!(player instanceof ServerPlayer) || player instanceof FakePlayer) {
            return false;
        }
        PlayerRemoval previous = PLAYER_REMOVAL.get();
        PLAYER_REMOVAL.set(new PlayerRemoval(level, pos.immutable()));
        try {
            return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
        } finally {
            if (previous == null) {
                PLAYER_REMOVAL.remove();
            } else {
                PLAYER_REMOVAL.set(previous);
            }
        }
    }

    public static boolean isPlayerRemoval(Level level, BlockPos pos) {
        PlayerRemoval removal = PLAYER_REMOVAL.get();
        return removal != null && removal.level() == level && removal.pos().equals(pos);
    }
}
