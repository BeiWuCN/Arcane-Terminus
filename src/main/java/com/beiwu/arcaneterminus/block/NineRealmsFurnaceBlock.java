package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.recipe.NineRealmsRecipe;

import com.beiwu.arcaneterminus.entity.CausalityCollapserPearlEntity;
import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATCriteria;
import com.leclowndu93150.thaumaturge.content.infernalfurnace.BlockEntityInfernalFurnace;
import com.leclowndu93150.thaumaturge.content.infernalfurnace.BlockInfernalFurnace;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerSwapQueue;
import com.leclowndu93150.thaumaturge.registry.TTBlockEntities;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.mojang.serialization.MapCodec;
import committee.nova.mods.avaritia.init.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class NineRealmsFurnaceBlock extends BlockInfernalFurnace {
    private static final MapCodec<NineRealmsFurnaceBlock> CODEC = simpleCodec(NineRealmsFurnaceBlock::new);
    public static final BooleanProperty COLLAPSED = BooleanProperty.create("collapsed");
    static final int FEED_TICKS = 24;
    public static final int COLLAPSE_TICKS = 32;
    private static final VoxelShape STAR_HITBOX = box(2, 2, 2, 14, 14, 14);
    private static final int FEED_STAR = 1;
    private static final int COLLAPSE_STAR = 2;
    private static final String STAR_CORE = "arcane_terminus:star_core";

    private final Map<BlockEntity, Long> collapses = new WeakHashMap<>();
    private final Map<BlockEntity, Pulse> clientPulses = new WeakHashMap<>();

    public NineRealmsFurnaceBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(COLLAPSED, false));
    }

    @Override
    protected MapCodec<NineRealmsFurnaceBlock> codec() {
        return CODEC;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, TTBlockEntities.INFERNAL_FURNACE.get(),
                NineRealmsFurnaceBlock::tick);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moving) {
        super.onPlace(state, level, pos, previous, moving);
        if (!level.isClientSide && previous.is(ModBlocks.star_fuel_block.get())
                && level.getBlockEntity(pos) instanceof BlockEntityInfernalFurnace furnace) {
            furnace.getPersistentData().putBoolean(STAR_CORE, true);
            furnace.setChanged();
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(COLLAPSED);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext collision
                && collision.getEntity() instanceof CausalityCollapserPearlEntity && !state.getValue(COLLAPSED)) {
            return STAR_HITBOX;
        }
        return super.getCollisionShape(state, level, pos, context);
    }

    public boolean collapse(Level level, BlockHitResult hit, Player player) {
        var pos = hit.getBlockPos();
        var state = level.getBlockState(pos);
        if (!(level instanceof ServerLevel server) || !state.is(this) || state.getValue(COLLAPSED)
                || !STAR_HITBOX.bounds().move(pos).inflate(1.0E-5).contains(hit.getLocation())
                || player.isSpectator() || !player.mayBuild() || !level.mayInteract(player, pos)
                || !level.isAreaLoaded(pos, 1)
                || !intact(level, pos, pos.relative(state.getValue(FACING).getOpposite()))) return false;
        if (!level.setBlockAndUpdate(pos, state.setValue(COLLAPSED, true))) return false;
        server.blockEvent(pos, this, COLLAPSE_STAR, 0);
        if (player instanceof ServerPlayer owner) ATCriteria.COLLAPSE.get().trigger(owner);
        server.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 0.35F, 0.65F);
        return true;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof ItemEntity item)) return;
        if (!(level instanceof ServerLevel) || !item.isAlive()
                || !(level.getBlockEntity(pos) instanceof BlockEntityInfernalFurnace furnace)) return;
        var batch = furnace.getExistingData(ATBlockEntities.FURNACE_BATCH);
        if (batch.isPresent() && batch.get().emitted(item)) return;
        var stack = item.getItem();
        if (!state.getValue(COLLAPSED) && NineRealmsRecipe.find(level, stack, false) == null
                && FurnaceMaterials.smelting(level, stack) == null) return;
        var rest = ItemHandlerHelper.insertItemStacked(furnace.inventory(), stack, false);
        if (rest.isEmpty()) item.discard();
        else if (rest.getCount() < stack.getCount()) item.setItem(rest);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int event, int data) {
        if (event != FEED_STAR && event != COLLAPSE_STAR) return super.triggerEvent(state, level, pos, event, data);
        if (!(level.getBlockEntity(pos) instanceof BlockEntityInfernalFurnace furnace)) return false;
        if (level.isClientSide) {
            long now = level.getGameTime();
            if (event == COLLAPSE_STAR) {
                collapses.put(furnace, now);
                clientPulses.remove(furnace);
            } else {
                clientPulses.put(furnace, new Pulse(now, expansion(furnace, now, 0)));
            }
        }
        return true;
    }

    public float collapseAge(BlockEntity furnace, long tick, float partialTick) {
        var start = collapses.get(furnace);
        if (start == null) return Float.POSITIVE_INFINITY;
        float age = tick - start + partialTick;
        if (age >= COLLAPSE_TICKS || age < 0) {
            collapses.remove(furnace);
            return Float.POSITIVE_INFINITY;
        }
        return age;
    }

    public float expansion(BlockEntity furnace, long tick, float partialTick) {
        Pulse pulse = clientPulses.get(furnace);
        if (pulse == null) return 0;
        float age = tick - pulse.start + partialTick;
        if (age < 0 || age >= FEED_TICKS) {
            clientPulses.remove(furnace);
            return 0;
        }
        float t = age < 4 ? age / 4 : (FEED_TICKS - age) / (FEED_TICKS - 4);
        float eased = t * t * (3 - 2 * t);
        return age < 4 ? pulse.initial + (1 - pulse.initial) * eased : eased;
    }

    private record Pulse(long start, float initial) {}

    private static void tick(Level level, BlockPos pos, BlockState state, BlockEntityInfernalFurnace furnace) {
        if (!(level instanceof ServerLevel server)) return;
        var batch = furnace.getData(ATBlockEntities.FURNACE_BATCH);
        var front = state.getValue(FACING).getOpposite();
        var mouth = pos.relative(front);
        if (!batch.hasWork(furnace) && (level.getGameTime() + pos.asLong()) % 10 != 0) return;
        if (!level.isAreaLoaded(pos, 1)) return;
        if (!intact(level, pos, mouth)) {
            for (var cell : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                if (DustTriggerSwapQueue.isBlocked(level, cell)) return;
            }
            Block core = hasStarCore(level, pos) ? ModBlocks.star_fuel_block.get()
                    : hasWall(level, pos, ATBlocks.STELLAR_MASONRY.get()) ? Blocks.LAVA : Blocks.AIR;
            level.setBlockAndUpdate(pos, core.defaultBlockState());
            return;
        }
        if (!level.isEmptyBlock(mouth) || !level.isLoaded(mouth.relative(front)) || level.hasNeighborSignal(pos)) return;
        if (batch.process(server, furnace, front, state.getValue(COLLAPSED))) {
            server.blockEvent(pos, state.getBlock(), FEED_STAR, 0);
        }
    }

    private static boolean hasStarCore(Level level, BlockPos pos) {
        return (level.getBlockEntity(pos) instanceof BlockEntityInfernalFurnace furnace
                && furnace.getPersistentData().getBoolean(STAR_CORE))
                || hasWall(level, pos, ATBlocks.FRAME_MASONRY.get());
    }

    private static boolean hasWall(Level level, BlockPos pos, Block wall) {
        for (var cell : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            if (level.isLoaded(cell) && level.getBlockState(cell).is(wall)) return true;
        }
        return false;
    }

    private static boolean intact(Level level, BlockPos pos, BlockPos mouth) {
        var bottom = level.getBlockState(pos.below());
        boolean constructs = bottom.is(ATBlocks.CONSTRUCT_MASONRY.get()) || bottom.is(ATBlocks.LIMIT_CONSTRUCT_MASONRY.get());
        var wall = bottom.is(ATBlocks.STELLAR_MASONRY.get()) ? ATBlocks.STELLAR_MASONRY.get() : ATBlocks.FRAME_MASONRY.get();
        var top = pos.above();
        for (var cell : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            if (cell.equals(pos) || cell.equals(mouth) || cell.equals(top)) continue;
            boolean corner = cell.getX() != pos.getX() && cell.getZ() != pos.getZ();
            Block expected = corner ? ATBlocks.EMBER_MASONRY.get()
                    : constructs && pos.distManhattan(cell) == 1 ? bottom.getBlock() : wall;
            if (!level.getBlockState(cell).is(expected)) return false;
        }
        return true;
    }

    private static void restoreOpening(Level level, BlockPos pos, BlockPos drop, Block block) {
        if (level.isLoaded(pos) && level.isEmptyBlock(pos)) {
            level.setBlockAndUpdate(pos, Block.updateFromNeighbourShapes(block.defaultBlockState(), level, pos));
        } else {
            popResource(level, drop, new ItemStack(block));
        }
    }

    @Override
    public void destroy(LevelAccessor level, BlockPos pos, BlockState state) {
        // The vanilla infernal furnace teardown would restore obsidian and summon a blaze.
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof BlockEntityInfernalFurnace furnace
                && furnace.getPersistentData().getBoolean(STAR_CORE)) {
            return List.of(new ItemStack(ModBlocks.star_fuel_block.get()));
        }
        return super.getDrops(state, params);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !next.is(this)) {
            var mouth = pos.relative(state.getValue(FACING).getOpposite());
            if (level.getBlockEntity(pos) instanceof BlockEntityInfernalFurnace furnace) {
                furnace.getData(ATBlockEntities.FURNACE_BATCH).dropOutputs(level, pos.above(2));
                var inventory = furnace.inventory();
                var drop = pos.above(2);
                for (int i = 0; i < inventory.getSlots(); i++) {
                    var stack = inventory.getStackInSlot(i);
                    if (stack.isEmpty()) continue;
                    inventory.setStackInSlot(i, ItemStack.EMPTY);
                    Containers.dropItemStack(level, drop.getX() + 0.5, drop.getY() + 0.5, drop.getZ() + 0.5, stack);
                }
            }
            boolean framed = hasStarCore(level, pos);
            boolean formed = false;
            Block construct = null;
            for (var cell : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                if (cell.equals(pos) || !level.isLoaded(cell)) continue;
                var shell = level.getBlockState(cell);
                if (shell.is(ATBlocks.EMBER_MASONRY.get())) {
                    formed = true;
                    level.setBlockAndUpdate(cell.immutable(), ModBlocks.blaze_cube_block.get().defaultBlockState());
                } else if (shell.is(ATBlocks.CONSTRUCT_MASONRY.get()) || shell.is(ATBlocks.LIMIT_CONSTRUCT_MASONRY.get())) {
                    construct = shell.is(ATBlocks.LIMIT_CONSTRUCT_MASONRY.get())
                            ? ATBlocks.LIMIT_ALCHEMICAL_CONSTRUCT.get() : TTBlocks.ALCHEMICAL_CONSTRUCT.get();
                    level.setBlockAndUpdate(cell.immutable(), construct.defaultBlockState());
                } else if (shell.is(ATBlocks.FRAME_MASONRY.get())) {
                    level.setBlockAndUpdate(cell.immutable(), ATBlocks.LIMIT_FRAME.get().defaultBlockState());
                } else if (shell.is(ATBlocks.STELLAR_MASONRY.get())) {
                    formed = true;
                    level.setBlockAndUpdate(cell.immutable(), ModBlocks.neutron.get().defaultBlockState());
                }
            }
            if (framed) {
                var drop = pos.above(2);
                restoreOpening(level, pos.above(), drop, construct != null ? construct : ATBlocks.LIMIT_FRAME.get());
                restoreOpening(level, mouth, drop, construct != null ? construct : ModBlocks.neutron.get());
            } else if (formed) {
                restoreOpening(level, mouth, pos.above(2), Blocks.IRON_BARS);
            }
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
