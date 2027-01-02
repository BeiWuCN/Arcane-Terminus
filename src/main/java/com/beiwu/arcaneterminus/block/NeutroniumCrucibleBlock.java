package com.beiwu.arcaneterminus.block;

import com.leclowndu93150.thaumaturge.content.crucible.BlockCrucible;
import com.leclowndu93150.thaumaturge.content.crucible.BlockEntityCrucible;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public final class NeutroniumCrucibleBlock extends BlockCrucible {
    public NeutroniumCrucibleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown() && !player.isCrouching()) return super.useWithoutItem(state, level, pos, player, hit);
        if (!player.getMainHandItem().isEmpty() || !player.mayBuild()) return InteractionResult.PASS;
        if (!(level.getBlockEntity(pos) instanceof BlockEntityCrucible crucible)) return InteractionResult.PASS;
        if (!level.isClientSide() && !crucible.getAspects().isEmpty()) {
            ((Contents) crucible).arcaneTerminus$clearAspects();
            crucible.setChangedAndSync();
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        this.spawnDestroyParticles(level, player, pos, state);
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state));
        return state;
    }

    public interface Contents {
        void arcaneTerminus$clearAspects();
    }
}
