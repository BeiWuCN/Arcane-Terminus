package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.recipe.NineRealmsRecipe;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.content.infernalfurnace.BlockEntityInfernalFurnace;
import com.leclowndu93150.thaumaturge.content.infernalfurnace.InfernalBonus;
import com.leclowndu93150.thaumaturge.registry.TTItemTags;
import committee.nova.mods.avaritia.common.entity.ImmortalItemEntity;
import committee.nova.mods.avaritia.init.registry.ModDataComponents;
import committee.nova.mods.avaritia.init.registry.ModEntities;
import committee.nova.mods.avaritia.init.registry.ModItems;
import committee.nova.mods.avaritia.init.registry.ModTags;
import committee.nova.mods.avaritia.util.ImmortalDropTransfer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.ObjLongConsumer;

public final class NineRealmsBatch implements INBTSerializable<CompoundTag> {
    public static final int MATTER_COST = 81;
    public static final int CRYSTAL_COST = 81;
    public static final int SINGULARITY_COST = 9;
    private static final String OUTPUT_ORIGIN = "arcane_terminus:furnace_output";
    public static final int BLOCK_COST = 81;
    private static final int BATCH_SIZE = NineRealmsRecipe.MAX_INPUT;
    private static final int INPUT_SLOTS = Math.ceilDiv(BATCH_SIZE, 64);
    private final Map<Product, Long> outputs = new LinkedHashMap<>();
    private final Map<Product, Long> singularityIcons = new LinkedHashMap<>();
    private final Map<ResourceLocation, BlockStock> blocks = new LinkedHashMap<>();
    private UUID outputId;
    private int matter;
    private int crystals;
    private int singularities;
    private BlockCapabilityCache<IItemHandler, Direction> destination;
    private int start;
    private long matterPulseEnd;
    private long crystalPulseEnd;
    private long singularityPulseEnd;

    boolean hasWork(BlockEntityInfernalFurnace furnace) {
        var inventory = furnace.inventory();
        if (inventory.getSlots() < INPUT_SLOTS) {
            var old = new ItemStack[inventory.getSlots()];
            for (int i = 0; i < old.length; i++) old[i] = inventory.getStackInSlot(i);
            inventory.setSize(INPUT_SLOTS);
            for (int i = 0; i < old.length; i++) {
                if (!old[i].isEmpty()) inventory.setStackInSlot(i, old[i]);
            }
        }
        if (!outputs.isEmpty()) return true;
        for (int i = 0; i < inventory.getSlots(); i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) return true;
        }
        return false;
    }

    boolean process(ServerLevel level, BlockEntityInfernalFurnace furnace, Direction front, boolean collapsed) {
        var inventory = furnace.inventory();
        var pos = furnace.getBlockPos();
        var target = pos.relative(front, 2);
        if (destination == null || !destination.pos().equals(target)) {
            destination = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, level, target, front.getOpposite());
        }
        var receiver = destination.getCapability();
        if (receiver == inventory || furnace.isRemoved()) return false;
        if (!outputs.isEmpty()) {
            deliver(level, furnace, front, receiver);
            return false;
        }
        int remaining = BATCH_SIZE;
        float experience = 0;
        Map<NineRealmsRecipe, List<Integer>> custom = new LinkedHashMap<>();
        for (int i = 0; i < inventory.getSlots() && remaining > 0; i++) {
            int slot = (start + i) % inventory.getSlots();
            var stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            var recipe = NineRealmsRecipe.find(level, stack, collapsed);
            if (recipe != null) {
                custom.computeIfAbsent(recipe, ignored -> new ArrayList<>()).add(slot);
                continue;
            }
            int amount = Math.min(remaining, stack.getCount());
            if (collapsed) {
                compress(level, stack, amount, level.getGameTime());
            } else {
                var match = FurnaceMaterials.smelting(level, stack);
                if (match == null) continue;
                var smelting = match.recipe();
                var material = match.input().item();
                var result = smelting.assemble(match.input(), level.registryAccess());
                if (result.isEmpty()) continue;
                if (receiver != null && !ItemHandlerHelper.insertItemStacked(receiver, result.copy(), true).isEmpty()) continue;
                if (furnace.isRemoved() || inventory.getStackInSlot(slot) != stack) return false;
                boolean cluster = material.is(TTItemTags.CLUSTERS);
                boolean ore = match.units() > 1 || material.is(Tags.Items.ORES) || material.is(Tags.Items.RAW_MATERIALS);
                int units = amount * match.units();
                add(result, (long) result.getCount() * units * (cluster ? 81 : ore ? 9 : 1));
                bonus(material, units, level.random);
                experience += smelting.getExperience() * result.getCount() * units;
            }
            inventory.setStackInSlot(slot, stack.copyWithCount(stack.getCount() - amount));
            remaining -= amount;
        }
        for (var entry : custom.entrySet()) {
            var recipe = entry.getKey();
            int available = 0;
            for (int slot : entry.getValue()) {
                var stack = inventory.getStackInSlot(slot);
                if (recipe.ingredient().test(stack)) available += stack.getCount();
            }
            int crafts = Math.min(remaining, available) / recipe.count();
            if (crafts == 0) continue;
            int consume = crafts * recipe.count();
            remaining -= consume;
            for (int slot : entry.getValue()) {
                if (consume == 0) break;
                var stack = inventory.getStackInSlot(slot);
                if (!recipe.ingredient().test(stack)) continue;
                int taken = Math.min(consume, stack.getCount());
                inventory.setStackInSlot(slot, stack.copyWithCount(stack.getCount() - taken));
                consume -= taken;
            }
            add(recipe.result(), (long) crafts * recipe.result().getCount());
        }
        if (remaining == BATCH_SIZE) return false;
        start = (start + 1) % inventory.getSlots();
        if (experience > 0) {
            ExperienceOrb.award(level, pos.relative(front).getCenter(), (int) Math.min(Integer.MAX_VALUE, experience + level.random.nextFloat()));
        }
        deliver(level, furnace, front, receiver);
        return !furnace.isRemoved();
    }

    public static boolean isCollapseProduct(ItemStack stack) {
        if (stack.is(ModItems.eternal_singularity.get()) || stack.is(ModItems.neutron_ingot.get())
                || stack.is(ModItems.infinity_catalyst.get())) return true;
        var id = stack.get(ModDataComponents.SINGULARITY_ID.get());
        return stack.is(ModItems.singularity.get()) && isEternalSingularity(id);
    }

    public static boolean isEternalSingularity(ResourceLocation id) {
        return id != null && id.getPath().equals("eternal_singularity");
    }

    public void forEachStored(BlockEntityInfernalFurnace furnace, ObjLongConsumer<ItemStack> visitor) {
        Map<Product, Long> stored = new LinkedHashMap<>();
        boolean collapsed = furnace.getBlockState().getValue(NineRealmsFurnaceBlock.COLLAPSED);
        long ordinary = matter;
        if (crystals > 0) stored.put(new Product(ATItems.INFINITUS_CRYSTAL.toStack()), (long) crystals);
        stored.putAll(singularityIcons);
        for (var stock : blocks.values()) {
            if (stock.amount > 0) stored.merge(new Product(stock.icon()), (long) stock.amount, Long::sum);
        }
        var inventory = furnace.inventory();
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            var stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            if (collapsed && !stack.is(ATItems.INFINITUS_CRYSTAL) && !stack.is(ModItems.singularity)
                    && NineRealmsRecipe.find(furnace.getLevel(), stack, true) == null
                    && !isCollapseProduct(stack) && FurnaceMaterials.lookup(furnace.getLevel(), stack).singularity() == null) {
                ordinary += stack.getCount();
            } else {
                stored.merge(icon(stack), (long) stack.getCount(), Long::sum);
            }
        }
        outputs.forEach((product, count) -> stored.merge(icon(product.stack), count, Long::sum));
        if (ordinary > 0) visitor.accept(new ItemStack(Items.BARRIER), ordinary);
        stored.forEach((product, count) -> visitor.accept(product.stack, count));
    }

    private static Product icon(ItemStack stack) {
        ItemStack sample = new ItemStack(stack.getItem());
        var key = ModDataComponents.SINGULARITY_ID.get();
        if (stack.is(ModItems.singularity) && stack.has(key)) sample.set(key, stack.get(key));
        return new Product(sample);
    }

    public List<ItemStack> collapseProducts(long tick) {
        var products = new ArrayList<ItemStack>(3);
        if (matter > 0 || tick < matterPulseEnd) products.add(ModItems.neutron_ingot.toStack());
        if (crystals > 0 || tick < crystalPulseEnd) products.add(ModItems.infinity_catalyst.toStack());
        if (singularities > 0 || tick < singularityPulseEnd) products.add(ModItems.eternal_singularity.toStack());
        blocks.forEach((id, stock) -> {
            if (stock.amount > 0 || tick < stock.pulseEnd) products.add(singularity(id));
        });
        return products;
    }

    public static ItemStack singularity(ResourceLocation id) {
        var result = ModItems.singularity.toStack();
        result.set(ModDataComponents.SINGULARITY_ID.get(), id);
        return result;
    }

    private record BlockStock(ResourceLocation block, int amount, long pulseEnd) {
        ItemStack icon() {
            return new ItemStack(BuiltInRegistries.ITEM.getOptional(block).orElse(Items.BARRIER));
        }
    }

    private void compress(Level level, ItemStack stack, int amount, long tick) {
        if (isCollapseProduct(stack)) {
            add(stack, amount);
            return;
        }
        long pulseEnd = tick + NineRealmsFurnaceBlock.FEED_TICKS;
        if (stack.is(ModItems.singularity.get())) {
            singularities += amount;
            singularityPulseEnd = pulseEnd;
            add(ModItems.eternal_singularity.toStack(), singularities / SINGULARITY_COST);
            singularities %= SINGULARITY_COST;
            if (singularities < amount) singularityIcons.clear();
            if (singularities > 0) singularityIcons.merge(icon(stack), (long) Math.min(amount, singularities), Long::sum);
        } else if (stack.is(ATItems.INFINITUS_CRYSTAL)) {
            crystals += amount;
            crystalPulseEnd = pulseEnd;
            add(ModItems.infinity_catalyst.toStack(), crystals / CRYSTAL_COST);
            crystals %= CRYSTAL_COST;
        } else {
            var id = FurnaceMaterials.lookup(level, stack).singularity();
            if (id != null) {
                blocks.values().removeIf(stock -> stock.amount == 0 && tick >= stock.pulseEnd);
                var prior = blocks.get(id);
                int count = amount + (prior == null ? 0 : prior.amount);
                add(singularity(id), count / BLOCK_COST);
                blocks.put(id, new BlockStock(BuiltInRegistries.ITEM.getKey(stack.getItem()), count % BLOCK_COST, pulseEnd));
                return;
            }
            matter += amount;
            matterPulseEnd = pulseEnd;
            add(ModItems.neutron_ingot.toStack(), matter / MATTER_COST);
            matter %= MATTER_COST;
        }
    }

    private void bonus(ItemStack stack, int amount, RandomSource random) {
        var bonuses = stack.getItemHolder().getData(InfernalBonus.DATA_MAP);
        if (bonuses == null) return;
        for (var bonus : bonuses) {
            float chance = Math.min(1, bonus.chance() * 81);
            for (int i = 0; i < amount; i++) {
                if (random.nextFloat() >= chance) continue;
                var item = bonus.items().getRandomElement(random);
                if (item.isPresent() && item.get().isBound()) {
                    add(new ItemStack(item.get()), Math.max(1, bonus.count().sample(random)));
                }
            }
        }
    }

    private void add(ItemStack stack, long amount) {
        if (amount > 0 && !stack.isEmpty()) outputs.merge(new Product(stack.copyWithCount(1)), amount, Long::sum);
    }

    boolean emitted(ItemEntity item) {
        if (outputId == null) return false;
        var data = item.getPersistentData();
        return data.hasUUID(OUTPUT_ORIGIN) && outputId.equals(data.getUUID(OUTPUT_ORIGIN));
    }

    private boolean eject(ServerLevel level, Vec3 mouth, Direction front, ItemStack stack) {
        var item = new ItemEntity(level, mouth.x, mouth.y, mouth.z, stack);
        // Re:Avaritia replaces ordinary drops on their first tick without copying entity data.
        if (ImmortalDropTransfer.appliesTo(item, ModTags.IMMORTAL_ITEM)) {
            item = ImmortalItemEntity.create(ModEntities.IMMORTAL.get(), level, mouth.x, mouth.y, mouth.z, stack);
            if (item == null) return false;
        }
        if (outputId == null) outputId = UUID.randomUUID();
        item.getPersistentData().putUUID(OUTPUT_ORIGIN, outputId);
        item.setDeltaMovement(front.getStepX() * 0.3, 0, front.getStepZ() * 0.3);
        return level.addFreshEntity(item);
    }

    private void deliver(ServerLevel level, BlockEntityInfernalFurnace furnace, Direction front, IItemHandler receiver) {
        var mouth = furnace.getBlockPos().relative(front).getCenter();
        int budget = receiver == null ? 16 : 144;
        while (!outputs.isEmpty() && budget-- > 0) {
            var entry = outputs.entrySet().iterator().next();
            var product = entry.getKey();
            int amount = (int) Math.min(product.stack.getMaxStackSize(), entry.getValue());
            var stack = product.stack.copyWithCount(amount);
            long left = entry.getValue() - amount;
            if (left == 0) outputs.remove(product);
            else entry.setValue(left);
            furnace.setChanged();
            if (receiver == null) {
                if (!eject(level, mouth, front, stack)) {
                    add(stack, amount);
                    return;
                }
            } else {
                var rest = ItemHandlerHelper.insertItemStacked(receiver, stack, false);
                if (!rest.isEmpty()) {
                    if (furnace.isRemoved()) Block.popResource(level, furnace.getBlockPos().above(2), rest);
                    else add(rest, rest.getCount());
                    return;
                }
            }
            if (furnace.isRemoved()) return;
        }
    }

    void dropOutputs(Level level, BlockPos pos) {
        for (var entry : outputs.entrySet()) {
            var stack = entry.getKey().stack;
            for (long count = entry.getValue(); count > 0; count -= stack.getMaxStackSize()) {
                Block.popResource(level, pos, stack.copyWithCount((int) Math.min(count, stack.getMaxStackSize())));
            }
        }
        outputs.clear();
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        if (outputId != null) tag.putUUID("OutputId", outputId);
        tag.putInt("Matter", matter);
        tag.putInt("Crystals", crystals);
        tag.putInt("Singularities", singularities);
        var materials = new CompoundTag();
        blocks.forEach((id, stock) -> {
            if (stock.amount == 0) return;
            var entry = new CompoundTag();
            entry.putString("Block", stock.block.toString());
            entry.putInt("Amount", stock.amount);
            materials.put(id.toString(), entry);
        });
        if (!materials.isEmpty()) tag.put("Blocks", materials);
        var icons = new ListTag();
        singularityIcons.forEach((p, count) -> icons.add(p.stack.copyWithCount(count.intValue()).save(registries)));
        if (!icons.isEmpty()) tag.put("MaterialIcons", icons);
        var list = new ListTag();
        outputs.forEach((product, amount) -> {
            var entry = new CompoundTag();
            entry.put("Item", product.stack.save(registries));
            entry.putLong("Amount", amount);
            list.add(entry);
        });
        tag.put("Outputs", list);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        matterPulseEnd = crystalPulseEnd = singularityPulseEnd = 0;
        outputId = tag.hasUUID("OutputId") ? tag.getUUID("OutputId") : null;
        matter = tag.getInt("Matter");
        crystals = tag.getInt("Crystals");
        singularities = tag.getInt("Singularities");
        singularityIcons.clear();
        blocks.clear();
        var materials = tag.getCompound("Blocks");
        for (var key : materials.getAllKeys()) {
            var id = ResourceLocation.tryParse(key);
            var entry = materials.getCompound(key);
            var block = ResourceLocation.tryParse(entry.getString("Block"));
            int amount = entry.getInt("Amount");
            if (id == null || block == null || amount <= 0 || amount >= BLOCK_COST) continue;
            blocks.put(id, new BlockStock(block, amount, 0));
        }
        int unmatched = singularities;
        for (Tag entry : tag.getList("MaterialIcons", Tag.TAG_COMPOUND)) {
            var stack = ItemStack.parseOptional(registries, (CompoundTag) entry);
            if (!stack.is(ModItems.singularity)) continue;
            int count = Math.min(unmatched, stack.getCount());
            if (count > 0) singularityIcons.merge(icon(stack), (long) count, Long::sum);
            unmatched -= count;
        }
        if (unmatched > 0) singularityIcons.merge(new Product(ModItems.singularity.toStack()), (long) unmatched, Long::sum);
        outputs.clear();
        for (Tag saved : tag.getList("Outputs", Tag.TAG_COMPOUND)) {
            var entry = (CompoundTag) saved;
            add(ItemStack.parseOptional(registries, entry.getCompound("Item")), entry.getLong("Amount"));
        }
    }

    private record Product(ItemStack stack) {
        @Override public int hashCode() { return ItemStack.hashItemAndComponents(stack); }
        @Override public boolean equals(Object other) {
            return other instanceof Product product && ItemStack.isSameItemSameComponents(stack, product.stack);
        }
    }
}
