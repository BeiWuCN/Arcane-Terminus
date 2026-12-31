package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.device.DeviceShapes;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.BlockEntityThaumatorium;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.BlockEntityThaumatoriumTop;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.MenuThaumatorium;
import com.leclowndu93150.thaumaturge.content.research.DeviceGate;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

import static net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;

public final class MyriadThaumatoriumBlock extends BaseEntityBlock {
    private static final MapCodec<MyriadThaumatoriumBlock> CODEC = simpleCodec(MyriadThaumatoriumBlock::new);
    private static final VoxelShape PORTS = Shapes.or(
            box(0, 5.5, 5.5, 1, 10.5, 10.5), box(15, 5.5, 5.5, 16, 10.5, 10.5),
            box(5.5, 5.5, 15, 10.5, 10.5, 16), box(1, 6, 6, 15, 10, 10), box(6, 6, 10, 10, 10, 15));
    private static final Map<Direction, VoxelShape> BASE = DeviceShapes.facingShapesFromNorth(Shapes.or(
            PORTS, box(1, 0, 1, 15, 2, 15), hexagon(2, 3, 13.5), hexagon(3, 4, 12.5), hexagon(4, 14, 12),
            hexagon(14, 15, 12.75), hexagon(15, 16, 14.25), box(5, 5, 0, 11, 11, 3)));
    private static final Map<Direction, VoxelShape> CROWN = DeviceShapes.facingShapesFromNorth(Shapes.or(
            PORTS, hexagon(0, 12, 15), hexagon(12, 13, 14.25), hexagon(13, 14, 12.75), hexagon(14, 16, 6),
            box(4.5, 4.5, 0.35, 11.5, 11.5, 1.55)));

    private static VoxelShape hexagon(double bottom, double top, double width) {
        double radius = width / 2;
        double depth = radius * 0.88;
        int steps = (int) Math.ceil(depth);
        VoxelShape shape = Shapes.empty();
        for (int i = 1; i <= steps; i++) {
            double halfDepth = depth * i / steps;
            double halfWidth = radius * (1 - (i - 0.5) / (2 * steps));
            shape = Shapes.or(shape, box(8 - halfWidth, bottom, 8 - halfDepth, 8 + halfWidth, top, 8 + halfDepth));
        }
        return shape;
    }

    public MyriadThaumatoriumBlock(Properties properties) {
        super(properties);
    }

    @Override protected MapCodec<MyriadThaumatoriumBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }
    @Override protected BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) { return state.setValue(FACING, mirror.mirror(state.getValue(FACING))); }

    private boolean top() {
        return this == ATBlocks.MYRIAD_THAUMATORIUM_TOP.get();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (top() ? CROWN : BASE).get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return top() ? new BlockEntityThaumatoriumTop(pos, state) : new BlockEntityThaumatorium(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || top() ? null : createTickerHelper(type, ATBlockEntities.MYRIAD_THAUMATORIUM.get(),
                (world, pos, block, tower) -> {
                    var upper = world.getBlockState(pos.above());
                    if (!upper.is(ATBlocks.MYRIAD_THAUMATORIUM_TOP.get()) || upper.getValue(FACING) != block.getValue(FACING)) {
                        world.destroyBlock(pos, true);
                        return;
                    }
                    if (world.getBlockState(pos.below()).is(ATBlocks.NEUTRONIUM_CRUCIBLE.get())
                            && world.isLoaded(pos.relative(block.getValue(FACING)))) {
                        BlockEntityThaumatorium.serverTick(world, pos, block, tower);
                    }
                });
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos base = top() ? pos.below() : pos;
        if (player instanceof ServerPlayer server && DeviceGate.passes(player, TTIds.rl("thaumatorium"))
                && level.getBlockState(base).is(ATBlocks.MYRIAD_THAUMATORIUM.get())
                && level.getBlockEntity(base) instanceof BlockEntityThaumatorium tower) {
            server.openMenu(new SimpleMenuProvider((id, inventory, user) -> new MenuThaumatorium(id, inventory, tower),
                    ATBlocks.MYRIAD_THAUMATORIUM.get().getName()), buf -> buf.writeBlockPos(base));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !next.is(this)) {
            if (level.getBlockEntity(pos) instanceof BlockEntityThaumatorium tower) tower.dropContents();
            var other = top() ? pos.below() : pos.above();
            if (level.getBlockState(other).is(top() ? ATBlocks.MYRIAD_THAUMATORIUM.get() : ATBlocks.MYRIAD_THAUMATORIUM_TOP.get())) {
                level.destroyBlock(other, true);
            }
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
