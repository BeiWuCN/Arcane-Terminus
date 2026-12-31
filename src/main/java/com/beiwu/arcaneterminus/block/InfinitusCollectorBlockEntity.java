package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.block.infinituscollector.InfinitusCollectorBlock;
import com.beiwu.arcaneterminus.block.infinituscollector.InfinitusCollectorTier;
import com.beiwu.arcaneterminus.config.ATServerConfigs;
import com.beiwu.arcaneterminus.menu.InfinitusCollectorMenu;
import com.beiwu.arcaneterminus.network.ATNetwork;
import com.beiwu.arcaneterminus.network.CollectorFlowPayload;
import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.nodes.NodeModifier;
import com.leclowndu93150.thaumaturge.api.nodes.NodeType;
import com.leclowndu93150.thaumaturge.api.transaction.Transaction;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import com.leclowndu93150.thaumaturge.content.aura.node.NodeData;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.serialization.TTNbt;
import committee.nova.mods.avaritia.api.common.tile.BaseInventoryTileEntity;
import committee.nova.mods.avaritia.api.common.wrapper.ItemStackWrapper;
import committee.nova.mods.avaritia.api.iface.ITileIO;
import committee.nova.mods.avaritia.core.io.SideConfiguration.SideMode;
import committee.nova.mods.avaritia.core.io.SideConfiguration;
import committee.nova.mods.avaritia.core.io.TileIOHandler;
import committee.nova.mods.avaritia.init.handler.NetworkHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class InfinitusCollectorBlockEntity extends BaseInventoryTileEntity implements ITileIO, WorldlyContainer {
    private static final int VIS_STEPS_PER_UNIT = 10;
    private static final int PROGRESS_SCALE = InfinitusCollectorProduction.SPEED_SCALE * 100;

    private final ItemStackWrapper inventory;
    private final TileIOHandler ioHandler;
    private final SimpleContainerData data;
    private SideConfiguration sideConfig = new SideConfiguration();
    private int activeOutputTick = 0;
    private int progress;
    private int settledVisSteps;
    private int progressFraction;
    private int cycleCost;
    private final InfinitusCollectorTier tier;
    private final InfinitusCollectorNodeState node = new InfinitusCollectorNodeState();

    public InfinitusCollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ATBlockEntities.INFINITUS_COLLECTOR.get(), pos, state);
        this.ioHandler = new TileIOHandler(this, InfinitusCollectorBlock.FACING);
        this.data = new SimpleContainerData(2);
        this.inventory = new ItemStackWrapper(1, slot -> this.setChangedAndDispatch());
        tier = ((InfinitusCollectorBlock) state.getBlock()).tier;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, InfinitusCollectorBlockEntity tile) {
        if (level instanceof ServerLevel server) {
            tile.tick(server, pos);
        }
    }

    private void tick(ServerLevel level, BlockPos pos) {
        if (++activeOutputTick >= 20) {
            activeOutputTick = 0;
            ioHandler.handleActiveIO();
        }
        ItemStack output = inventory.getStackInSlot(0);
        ItemStack product = tier.createProductionStack();
        boolean blocked = !output.isEmpty() && (output.getCount() >= output.getMaxStackSize()
                || !ItemStack.isSameItemSameComponents(output, product));
        List<BlockEntityNode> sources = blocked && node.data() != null ? List.of() : activeSources();
        if (node.data() == null && node.capture(sources.isEmpty()
                ? InfinitusCollectorNodeState.findNearby(level, pos) : sources.getFirst())) {
            setChangedAndDispatch();
        }

        if (blocked || (drawsFromNode() && sources.isEmpty()) || (tier == InfinitusCollectorTier.ENDLESS && node.data() == null)) {
            updateLit(level, pos, false);
            return;
        }
        long credit = InfinitusCollectorProduction.nodeSpeed(tier, sources) * ATServerConfigs.COLLECTOR_SPEED.getAsInt()
                + progressFraction;
        int requested = (int) Math.min(credit / PROGRESS_SCALE, tier.productionTicks - progress);
        if (requested == 0) {
            progressFraction = (int) credit;
            setChanged();
            return;
        }
        if (progress == 0) cycleCost = tier.costPerCrystal();
        int step = switch (tier) {
            case DEFAULT -> advanceWithAmbientVis(level, pos, requested);
            case COMPACT, DENSE -> InfinitusCollectorProduction.advanceWithNodes(
                    sources, tier.productionTicks, progress, requested, cycleCost);
            case ENDLESS -> requested;
        };
        updateLit(level, pos, step > 0);
        if (step == 0) return;
        progressFraction = (int) (credit % PROGRESS_SCALE);
        int previousProgress = progress;
        progress += step;
        syncMenuProgress();
        setChanged();
        if (previousProgress == 0 || progress / 10 > previousProgress / 10) {
            for (BlockEntityNode source : sources) spawnNodeFlow(level, source.getBlockPos());
        }
        if (progress >= tier.productionTicks) {
            progress = 0;
            settledVisSteps = 0;
            syncMenuProgress();
            inventory.setStackInSlot(0, product.copyWithCount(output.getCount() + 1));
        }
    }

    private int advanceWithAmbientVis(ServerLevel level, BlockPos pos, int requested) {
        int advanced = 0;
        while (advanced < requested && canAdvanceWithAmbientVis(level, pos, progress + advanced)) advanced++;
        return advanced;
    }

    private boolean canAdvanceWithAmbientVis(ServerLevel level, BlockPos pos, int current) {
        int totalSteps = cycleCost * VIS_STEPS_PER_UNIT;
        int duration = tier.productionTicks;
        int earnedSteps = (int) ((long) current * totalSteps / duration);
        int nextSteps = (int) ((current + 1L) * totalSteps / duration);
        int due = nextSteps - settledVisSteps;
        if (earnedSteps == nextSteps || due <= 0) {
            return true;
        }

        float available = AuraHelper.getVis(level, pos);
        boolean enoughForNextStep = available >= (float) due / VIS_STEPS_PER_UNIT;
        if (enoughForNextStep && nextSteps < totalSteps) {
            return true;
        }

        // At a stall, pay only for progress already reached, rounded down to whole 0.1 Vis steps.
        int affordableSteps = (int) (available * VIS_STEPS_PER_UNIT);
        if ((float) affordableSteps / VIS_STEPS_PER_UNIT > available) {
            affordableSteps--;
        }
        int batch = enoughForNextStep ? due : Math.min(earnedSteps - settledVisSteps, affordableSteps);
        if (batch <= 0) {
            return false;
        }
        float cost = (float) batch / VIS_STEPS_PER_UNIT;
        try (Transaction transaction = Transaction.openRoot()) {
            if (AuraHelper.drainVis(level, pos, cost, transaction) < cost) {
                return false;
            }
            transaction.commit();
        }
        settledVisSteps += batch;
        setChanged();
        ATNetwork.syncAura(level, pos);
        return enoughForNextStep;
    }

    private void updateLit(ServerLevel level, BlockPos pos, boolean lit) {
        BlockState state = getBlockState();
        if (state.getValue(InfinitusCollectorBlock.LIT) != lit) {
            level.setBlock(pos, state.setValue(InfinitusCollectorBlock.LIT, lit), Block.UPDATE_CLIENTS);
        }
    }

    private void syncMenuProgress() {
        // Container data packets send each slot as a signed short.
        data.set(0, (short) progress);
        data.set(1, (short) (progress >>> 16));
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        progress = Math.clamp(input.getInt("progress"), 0, tier.productionTicks - 1);
        progressFraction = Math.clamp(input.contains("progress_fraction") ? input.getInt("progress_fraction")
                : input.getInt("node_progress_fraction") * 100L, 0, PROGRESS_SCALE - 1);
        cycleCost = progress > 0 && input.contains("cycle_cost") && tier != InfinitusCollectorTier.ENDLESS
                ? Math.clamp(input.getInt("cycle_cost"), 1, ATServerConfigs.MAX_CRYSTAL_COST) : tier.defaultCost();
        settledVisSteps = 0;
        if (tier == InfinitusCollectorTier.DEFAULT && progress > 0) {
            int legacyInterval = Math.max(1, tier.productionTicks / 100);
            int previouslyPaid = ((progress - 1) / legacyInterval + 1) * VIS_STEPS_PER_UNIT;
            settledVisSteps = Math.clamp(input.contains("settled_vis_steps")
                    ? input.getInt("settled_vis_steps") : previouslyPaid, 0, cycleCost * VIS_STEPS_PER_UNIT);
        }
        syncMenuProgress();
        TTNbt.read(input, "SideConfig", CompoundTag.CODEC, registries)
                .ifPresent(tag -> sideConfig = SideConfiguration.fromNBT(tag));
        node.load(input, registries);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        output.putInt("progress", progress);
        output.putInt("progress_fraction", progressFraction);
        if (progress > 0) output.putInt("cycle_cost", cycleCost);
        if (tier == InfinitusCollectorTier.DEFAULT) {
            output.putInt("settled_vis_steps", settledVisSteps);
        }
        TTNbt.store(output, "SideConfig", CompoundTag.CODEC, registries, sideConfig.toNBT());
        node.save(output, registries);
    }

    @Override
    public void applyImplicitComponents(@NonNull DataComponentInput components) {
        super.applyImplicitComponents(components);
        NodeData data = components.get(TTDataComponents.NODE_DATA.get());
        if (data != null) {
            node.set(data);
        }
    }

    @Override
    public void collectImplicitComponents(DataComponentMap.@NonNull Builder components) {
        super.collectImplicitComponents(components);
        if (node.data() != null) {
            components.set(TTDataComponents.NODE_DATA.get(), node.data());
        }
    }

    @Override
    public @NotNull ItemStackWrapper getInventory() {
        return this.inventory;
    }

    private boolean drawsFromNode() {
        return tier == InfinitusCollectorTier.COMPACT || tier == InfinitusCollectorTier.DENSE;
    }

    public boolean isNodeInletOpen() {
        if (level == null) return false;
        BlockPos above = worldPosition.above();
        if (level.getBlockEntity(above) instanceof BlockEntityNode) return !NodeAnchorBlockEntity.protects(level, above);
        return level.getBlockState(above).getCollisionShape(level, above).isEmpty();
    }

    private List<BlockEntityNode> activeSources() {
        return level != null && drawsFromNode() && isNodeInletOpen()
                ? InfinitusCollectorNodeState.findSources(level, worldPosition) : List.of();
    }

    public record SourceInfo(int complexity, NodeType type, @Nullable NodeModifier modifier) {}

    public @Nullable SourceInfo sourceInfo() {
        var sources = activeSources();
        if (sources.isEmpty()) return null;
        var primary = sources.getFirst();
        return new SourceInfo(InfinitusCollectorProduction.complexity(sources),
                primary.getNodeType(), primary.getNodeModifier());
    }

    private void spawnNodeFlow(ServerLevel level, BlockPos nodePos) {
        PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(worldPosition),
                new CollectorFlowPayload(nodePos, worldPosition));
    }

    @Override
    public @NotNull Component getDisplayName() {
        return this.getBlockState().getBlock().getName();
    }

    @Nullable
    public NodeData getNodeData() {
        return node.data();
    }

    @Nullable
    public AspectList getRemainingAspects() {
        return node.remaining();
    }

    public @Nullable AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInventory) {
        return new InfinitusCollectorMenu(windowId, playerInventory, this.getBlockPos(), this.data);
    }

    public InfinitusCollectorTier getTier() {
        return this.tier;
    }

    public int getProductionTicks() {
        return this.tier.productionTicks;
    }

    public int getProgress() {
        return this.progress;
    }

    public ItemStack getProduction() {
        return this.tier.createProductionStack();
    }

    public SideConfiguration getSideConfiguration() {
        return this.sideConfig;
    }

    @Override
    public void setSideConfiguration(SideConfiguration config) {
        for (Direction direction : Direction.values()) {
            SideMode mode = config.getSideMode(direction);
            if (mode != SideMode.PASSIVE_OUTPUT && mode != SideMode.ACTIVE_OUTPUT) {
                config.setSideMode(direction, SideMode.OFF);
            }
        }
        sideConfig = config;
        setIOChange();
        if (level instanceof ServerLevel server) {
            NetworkHandler.sendSideConfigSync(server, worldPosition, config);
        }
    }

    @Override
    public void setIOChange() {
        invalidateCapabilities();
        setChangedAndDispatch();
    }

    @Override
    public void cycleSideModeForNeutronCollector(Direction direction) {
        sideConfig.setSideMode(direction, switch (sideConfig.getSideMode(direction)) {
            case OFF -> SideMode.PASSIVE_OUTPUT;
            case PASSIVE_OUTPUT -> SideMode.ACTIVE_OUTPUT;
            default -> SideMode.OFF;
        });
        setSideConfiguration(sideConfig);
    }

    @Override
    public void extractFromHandler(IItemHandler externalHandler, Direction fromSide) {}

    @Override
    public void insertToHandler(IItemHandler externalHandler, Direction toSide) {
        ItemStack output = inventory.getStackInSlot(0);
        if (output.isEmpty() || externalHandler == inventory) return;
        ItemStack remainder = ItemHandlerHelper.insertItemStacked(externalHandler, output.copy(), false);
        if (remainder.getCount() < output.getCount()) inventory.setStackInSlot(0, remainder);
    }

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction direction) {
        return ioHandler.shouldAllowPassiveIO(direction) ? new int[]{0} : new int[0];
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, @NotNull Direction direction) {
        return slot == 0 && !stack.isEmpty() && ioHandler.shouldAllowPassiveIO(direction)
                && ItemStack.isSameItemSameComponents(getItem(0), getProduction());
    }

    public int getContainerSize() {
        return this.getInventory().getSlots();
    }

    public boolean isEmpty() {
        return this.inventory.getStackInSlot(0).isEmpty();
    }

    public @NotNull ItemStack getItem(int slot) {
        return slot == 0
                ? this.inventory.getStackInSlot(0)
                : ItemStack.EMPTY;
    }

    public @NotNull ItemStack removeItem(int slot, int amount) {
        return slot == 0
                ? this.inventory.extractItem(0, amount, false)
                : ItemStack.EMPTY;
    }

    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        if (slot != 0) return ItemStack.EMPTY;
        ItemStack result = this.inventory.getStackInSlot(0);
        this.inventory.setStackInSlot(0, ItemStack.EMPTY);
        return result;
    }

    public void setItem(int slot, @NotNull ItemStack itemStack) {
        if (slot == 0) inventory.setStackInSlot(0, itemStack);
    }

    public boolean stillValid(@NotNull Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    public void clearContent() {
        this.inventory.setStackInSlot(0, ItemStack.EMPTY);
    }
}
