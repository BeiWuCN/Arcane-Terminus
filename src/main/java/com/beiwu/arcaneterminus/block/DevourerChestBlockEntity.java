package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.mixin.ItemPickupDelayAccessor;
import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import committee.nova.mods.avaritia.common.menu.InfinityChestMenu;
import committee.nova.mods.avaritia.common.tile.InfinityChestTile;
import net.minecraft.world.entity.player.Inventory;
import committee.nova.mods.avaritia.core.chest.ServerChestManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.EnumMap;

public final class DevourerChestBlockEntity extends InfinityChestTile {
    private static final int BITE = 2;
    public static final int TOGGLE = 3;
    public static final int CYCLE_RADIUS = 4;
    private static final int MAX_RADIUS = 16;
    private static final int PICKUP_LIMIT = 64;
    private static final EntityTypeTest<Entity, ItemEntity> ITEMS = EntityTypeTest.forClass(ItemEntity.class);
    private AABB collectionArea;
    private int radius;
    private boolean enabled = true;
    private boolean collecting;
    private final EnumMap<Direction, BlockCapabilityCache<IItemHandler, Direction>> outputs = new EnumMap<>(Direction.class);
    private NonNullList<ItemStack> legacy;
    private long lastBite = -10;
    private int slot;
    private int side;
    private int signal;

    public DevourerChestBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
        setRadius(MAX_RADIUS);
    }

    public boolean enabled() {
        return enabled;
    }

    public int radius() {
        return radius;
    }

    private void setRadius(int value) {
        radius = value > 0 && value <= MAX_RADIUS ? value : MAX_RADIUS;
        collectionArea = new AABB(worldPosition).inflate(radius);
    }

    boolean configure(Player player, int action) {
        if (!(level instanceof ServerLevel server) || player.level() != server || player.isSpectator()
                || !server.hasChunkAt(worldPosition) || server.getBlockEntity(worldPosition) != this
                || !player.canInteractWithBlock(worldPosition, 1.0) || !server.mayInteract(player, worldPosition)
                || isLocked() && !player.getUUID().equals(getOwner())) return false;
        switch (action) {
            case TOGGLE -> enabled = !enabled;
            case CYCLE_RADIUS -> setRadius(radius == MAX_RADIUS ? 1 : radius + 1);
            default -> { return false; }
        }
        collecting = false;
        setChanged();
        server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        return true;
    }

    @Override
    public InfinityChestMenu createMenu(int id, Inventory inventory, Player player) {
        return new InfinityChestMenu(id, player, this) {
            @Override
            public boolean clickMenuButton(Player sender, int action) {
                if (action != TOGGLE && action != CYCLE_RADIUS) return super.clickMenuButton(sender, action);
                return sender.containerMenu == this && stillValid(sender) && canPlayerModify(sender)
                        && configure(sender, action);
            }
        };
    }

    @Override public BlockEntityType<?> getType() { return ATBlockEntities.DEVOURER_CHEST.get(); }
    @Override public Component getDisplayName() { return ATBlocks.DEVOURER_CHEST.get().getName(); }

    public boolean ready() {
        return level instanceof ServerLevel && getOwner() != null && ServerChestManager.getInstance() != null
                && getChest().isLoadComplete() && !getChest().isRemoved();
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return ready() ? super.insertItem(slot, stack, simulate) : stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ready() ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Enabled", enabled);
        tag.putInt("CollectionRadius", radius);
        if (legacy != null) ContainerHelper.saveAllItems(tag, legacy, registries);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        enabled = !tag.contains("Enabled") || tag.getBoolean("Enabled");
        setRadius(tag.getInt("CollectionRadius"));
        legacy = null;
        if (tag.contains("Items")) {
            legacy = NonNullList.withSize(54, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tag, legacy, registries);
        }
    }

    private void migrate() {
        boolean pending = false;
        for (int i = 0; i < legacy.size(); i++) {
            var stack = legacy.get(i);
            if (stack.isEmpty()) continue;
            var rest = getChest().insertItem(0, stack, false);
            if (rest.getCount() != stack.getCount()) {
                legacy.set(i, rest);
                setChanged();
            }
            pending |= !rest.isEmpty();
        }
        if (!pending) legacy = null;
    }

    void dropLegacyContents() {
        if (legacy != null && level != null) {
            Containers.dropContents(level, worldPosition, legacy);
            legacy = null;
        }
    }

    @Override
    public boolean triggerEvent(int id, int value) {
        if (id != BITE) return super.triggerEvent(id, value);
        if (level != null) lastBite = level.getGameTime();
        return true;
    }

    @Override
    public float getOpenNess(float partialTick) {
        float open = super.getOpenNess(partialTick);
        if (level == null) return open;
        float age = level.getGameTime() - lastBite + partialTick;
        return Math.max(open, 0.115F * (1 - Math.abs(age - 3) / 3));
    }

    static void tick(Level level, BlockPos pos, BlockState state, DevourerChestBlockEntity chest) {
        if (!(level instanceof ServerLevel server)) return;
        long phase = level.getGameTime() + pos.asLong();
        boolean transfer = phase % 5 == 0;
        boolean scan = chest.collecting || (phase & 1) == 0;
        if ((!transfer && !scan) || !chest.ready()) return;
        if (transfer) {
            if (chest.legacy != null) chest.migrate();
            int signal = Math.min(15, chest.getChest().storageItems.size());
            if (signal != chest.signal) {
                chest.signal = signal;
                level.updateNeighbourForOutputSignal(pos, state.getBlock());
            }
        }
        chest.collecting = false;
        if (!chest.enabled || level.hasNeighborSignal(pos)) return;
        if (transfer) chest.dispatch(server);
        if (!scan || chest.isRemoved()) return;
        var nearby = new ArrayList<ItemEntity>();
        server.getEntities(ITEMS, chest.collectionArea,
                item -> canCollect(item) && chest.collectionArea.contains(item.position()), nearby, PICKUP_LIMIT);
        if (nearby.isEmpty()) return;
        var storage = chest.getChest();
        for (var entity : nearby) {
            var stack = entity.getItem();
            var rest = storage.insertItem(0, stack, false);
            if (rest.getCount() == stack.getCount()) continue;
            if (rest.isEmpty()) entity.discard();
            else entity.setItem(rest);
            chest.collecting = true;
        }
        if (chest.collecting && level.getGameTime() - chest.lastBite >= 7) {
            level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.BLOCKS, 0.25F, 0.8F);
            level.blockEvent(pos, state.getBlock(), BITE, 0);
        }
    }

    private static boolean canCollect(ItemEntity item) {
        if (!item.isAlive() || item.getTarget() != null) return false;
        if (!item.hasPickUpDelay()) return true;
        int delay = ((ItemPickupDelayAccessor) item).arcaneTerminus$pickupDelay();
        if (delay > 40 || item.getAge() < 0) return false;
        // Vanilla counts age up while counting down the block drop or player throw delay.
        int initial = delay + item.getAge();
        return initial == 10 || initial == 40 && item.getOwner() instanceof Player;
    }

    private void dispatch(ServerLevel level) {
        var storage = getChest();
        if (storage.isEmpty()) return;
        int size = storage.getSlots();
        for (int i = 0; i < Math.min(size, 64); i++) {
            int current = slot % size;
            slot = (current + 1) % size;
            var stack = storage.extractItem(current, Integer.MAX_VALUE, true);
            if (stack.isEmpty()) continue;
            for (int n = 0; n < 4; n++) {
                Direction dir = Direction.from2DDataValue((side + n) % 4);
                if (send(level, dir, current, stack)) {
                    side = (side + n + 1) % 4;
                    return;
                }
            }
            send(level, Direction.DOWN, current, stack);
            return;
        }
    }

    private boolean send(ServerLevel level, Direction dir, int current, ItemStack stack) {
        var dest = worldPosition.relative(dir);
        if (!level.isLoaded(dest) || level.getBlockState(dest).is(ATBlocks.DEVOURER_CHEST.get())) return false;
        var target = outputs.computeIfAbsent(dir, face ->
                BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, level, dest, face.getOpposite())).getCapability();
        var storage = getChest();
        if (target == null || target == this || target == storage
                || target instanceof InfinityChestTile other && other.getChest() == storage) return false;
        if (dir != Direction.DOWN && !matches(target, stack)) return false;
        int accepted = stack.getCount() - ItemHandlerHelper.insertItemStacked(target, stack.copy(), true).getCount();
        if (accepted <= 0 || isRemoved() || !ItemStack.isSameItemSameComponents(storage.getStackInSlot(current), stack)) return false;
        var offered = storage.extractItem(current, accepted, false);
        var rest = ItemHandlerHelper.insertItemStacked(target, offered, false);
        if (!rest.isEmpty()) {
            var overflow = storage.insertItem(0, rest, false);
            if (!overflow.isEmpty()) Containers.dropItemStack(level, worldPosition.getX() + 0.5,
                    worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, overflow);
        }
        return offered.getCount() > rest.getCount();
    }

    private static boolean matches(IItemHandler target, ItemStack stack) {
        for (int i = 0; i < target.getSlots(); i++) {
            if (ItemStack.isSameItemSameComponents(target.getStackInSlot(i), stack)) return true;
        }
        return false;
    }
}
