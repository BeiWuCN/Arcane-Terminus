package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.api.casters.IInteractWithCaster;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class HalahalaUrnBlock extends Block implements EntityBlock, IInteractWithCaster {
    private static final VoxelShape SHAPE = Shapes.or(
            box(4, 0, 4, 12, 1, 12), box(3, 1, 3, 13, 9, 13),
            box(4, 9, 4, 12, 10, 12), box(5, 10, 5, 11, 13, 11),
            box(4, 13, 4, 12, 16, 12));

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void allowSeedInteraction(PlayerInteractEvent.RightClickBlock event) {
        if (event.getUseBlock() != TriState.DEFAULT || !event.getEntity().isShiftKeyDown()) return;
        boolean retrieving = event.getHand() == InteractionHand.MAIN_HAND && event.getItemStack().isEmpty()
                && !event.getEntity().getOffhandItem().is(TTItems.VOID_SEED)
                && !event.getEntity().getOffhandItem().is(ATItems.PULVIS_PHILOSOPHORUM)
                && !(event.getEntity().getOffhandItem().getItem() instanceof ItemWand);
        if ((retrieving || event.getItemStack().is(TTItems.VOID_SEED))
                && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof HalahalaUrnBlock) {
            event.setUseBlock(TriState.TRUE);
        }
    }

    public HalahalaUrnBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onCasterRightClick(Level level, ItemStack stack, Player player, BlockPos pos,
                                      Direction side, InteractionHand hand) {
        if (!(stack.getItem() instanceof ItemWand) || !player.mayBuild() || player.isSpectator()
                || !level.mayInteract(player, pos)
                || !(level.getBlockEntity(pos) instanceof HalahalaUrnBlockEntity urn)) return false;
        if (!level.isClientSide()) {
            urn.setRunning(!player.isShiftKeyDown());
            player.displayClientMessage(Component.translatable(urn.isRunning()
                    ? "message.arcane_terminus.urn.running" : "message.arcane_terminus.urn.stopped"), true);
        }
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HalahalaUrnBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ATBlockEntities.HALAHALA_URN.get()) return null;
        return (world, pos, current, entity) -> HalahalaUrnBlockEntity.tick(world, pos, current, (HalahalaUrnBlockEntity) entity);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                               Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(TTItems.VOID_SEED) && player.mayBuild()
                && level.getBlockEntity(pos) instanceof HalahalaUrnBlockEntity urn) {
            if (urn.catalyst().isEmpty() && !level.isClientSide()) urn.insert(stack);
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty() || !player.mayBuild()
                || player.getOffhandItem().is(ATItems.PULVIS_PHILOSOPHORUM)
                || player.getOffhandItem().getItem() instanceof ItemWand
                || !(level.getBlockEntity(pos) instanceof HalahalaUrnBlockEntity urn)) return InteractionResult.PASS;
        if (urn.catalyst().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            ItemStack stack = urn.removeCatalyst();
            if (!stack.isEmpty() && !player.getInventory().add(stack)) player.drop(stack, false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide() && !next.is(this) && level.getBlockEntity(pos) instanceof HalahalaUrnBlockEntity urn) {
            popResource(level, pos, urn.removeCatalyst());
            for (ItemStack output = urn.removePendingSeeds(); !output.isEmpty(); output = urn.removePendingSeeds()) {
                popResource(level, pos, output);
            }
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
