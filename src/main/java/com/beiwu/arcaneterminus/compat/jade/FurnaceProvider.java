package com.beiwu.arcaneterminus.compat.jade;

import com.beiwu.arcaneterminus.block.NineRealmsFurnaceBlock;
import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.content.infernalfurnace.BlockEntityInfernalFurnace;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.ui.IElementHelper;

import java.util.ArrayList;
import java.util.List;

enum FurnaceProvider implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {
    INSTANCE;

    private record StoredItem(ItemStack stack, long amount) {}

    private static final StreamCodec<RegistryFriendlyByteBuf, List<StoredItem>> STORED_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, StoredItem::stack, ByteBufCodecs.VAR_LONG, StoredItem::amount, StoredItem::new
    ).apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> PRODUCT_CODEC =
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list());

    private static final String KEY = "jade.arcane_terminus.nine_realms_furnace.";
    private static final String STORED = "arcane_terminus:stored";
    private static final String PRODUCTS = "arcane_terminus:collapse_products";
    private static final String STATE = "arcane_terminus:collapsed";

    @Override
    public @NonNull ResourceLocation getUid() {
        return JadeOption.NINE_REALMS_FURNACE.id;
    }

    private static @Nullable BlockPos core(Level level, BlockPos pos) {
        if (level.getBlockState(pos).is(ATBlocks.NINE_REALMS_FURNACE.get())) return pos;
        for (var cell : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            if (level.isLoaded(cell) && level.getBlockState(cell).is(ATBlocks.NINE_REALMS_FURNACE.get())) {
                return cell.immutable();
            }
        }
        return null;
    }

    @Override
    public void appendServerData(@NonNull CompoundTag tag, @NonNull BlockAccessor accessor) {
        var level = accessor.getLevel();
        var center = core(level, accessor.getPosition());
        if (center == null) return;
        var state = level.getBlockState(center);
        boolean collapsed = state.getValue(NineRealmsFurnaceBlock.COLLAPSED);
        tag.putBoolean(STATE, collapsed);
        if (!(level.getBlockEntity(center) instanceof BlockEntityInfernalFurnace furnace)) return;
        var batch = furnace.getExistingData(ATBlockEntities.FURNACE_BATCH);
        if (batch.isEmpty()) return;
        var stored = new ArrayList<StoredItem>();
        batch.get().forEachStored(furnace, (stack, count) -> stored.add(new StoredItem(stack, count)));
        if (!stored.isEmpty()) tag.put(STORED, accessor.encodeAsNbt(STORED_CODEC, stored));
        if (!collapsed || level.hasNeighborSignal(center)
                || !level.isEmptyBlock(center.relative(state.getValue(NineRealmsFurnaceBlock.FACING).getOpposite()))) return;
        var products = batch.get().collapseProducts(level.getGameTime());
        if (!products.isEmpty()) tag.put(PRODUCTS, accessor.encodeAsNbt(PRODUCT_CODEC, products));
    }

    @Override
    public void appendTooltip(@NonNull ITooltip tooltip, @NonNull BlockAccessor accessor, @NonNull IPluginConfig config) {
        var data = accessor.getServerData();
        if (!data.contains(STATE)) return;
        boolean collapsed = data.getBoolean(STATE);
        int index = Math.min(1, tooltip.size());
        tooltip.add(index++, furnaceState(collapsed));
        var elements = IElementHelper.get();
        int column = 0;
        var stored = data.contains(STORED) ? accessor.decodeFromNbt(STORED_CODEC, data.get(STORED)).orElse(List.of())
                : List.<StoredItem>of();
        for (var icon : stored) {
            var stack = icon.stack();
            if (stack.isEmpty()) continue;
            if (column == 0) tooltip.add(index++, Component.translatable(KEY + "stored"));
            long count = icon.amount();
            var item = elements.item(stack, 0.8F, count == 1 ? "" : Long.toString(count));
            if (column++ % 9 == 0) tooltip.add(index++, item);
            else tooltip.append(index - 1, item);
        }
        if (!collapsed || !data.contains(PRODUCTS)) return;
        boolean heading = false;
        for (var product : accessor.decodeFromNbt(PRODUCT_CODEC, data.get(PRODUCTS)).orElse(List.of())) {
            if (product.isEmpty()) continue;
            if (!heading) {
                tooltip.add(index++, Component.translatable(KEY + "crafting"));
                heading = true;
            }
            tooltip.add(index, elements.smallItem(product));
            tooltip.append(index, elements.spacer(3, 0));
            tooltip.append(index++, elements.text(product.getHoverName()));
        }
    }

    private static Component furnaceState(boolean collapsed) {
        String text = Component.translatable(KEY + (collapsed ? "black_hole" : "star")).getString();
        int from = collapsed ? 0xFF428FFF : 0xFFFF721B;
        int to = collapsed ? 0xFFF6FCFF : 0xFFFFEA65;
        double phase = (Util.getMillis() % 2400L) * Math.TAU / 2400;
        var line = Component.empty();
        for (int i = 0, index = 0; i < text.length(); index++) {
            int next = text.offsetByCodePoints(i, 1);
            float mix = (float) (0.5 + 0.5 * Math.cos(phase - index * 0.95));
            line.append(Component.literal(text.substring(i, next)).withColor(FastColor.ARGB32.lerp(mix, from, to) & 0xFFFFFF));
            i = next;
        }
        return line;
    }
}
