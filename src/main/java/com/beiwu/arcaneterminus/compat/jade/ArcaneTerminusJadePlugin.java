package com.beiwu.arcaneterminus.compat.jade;

import snownee.jade.api.ui.ITextElement;
import net.minecraft.world.phys.Vec2;
import com.beiwu.arcaneterminus.block.CosmicNeutroniumEssentiaSmelteryBlockEntity;
import com.beiwu.arcaneterminus.block.DevourerChestBlockEntity;
import com.beiwu.arcaneterminus.block.HalahalaUrnBlockEntity;
import com.beiwu.arcaneterminus.block.HalahalaUrnBlock;
import com.beiwu.arcaneterminus.block.OriginJarBlock;
import com.beiwu.arcaneterminus.block.NineRealmsFurnaceBlock;
import com.beiwu.arcaneterminus.block.FurnaceWallBlock;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.block.infinituscollector.InfinitusCollectorBlock;
import com.leclowndu93150.thaumaturge.compat.jade.BlockDetailsDataProvider;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockNode;
import org.jspecify.annotations.NonNull;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.JadeIds;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.theme.IThemeHelper;

@WailaPlugin
public final class ArcaneTerminusJadePlugin implements IWailaPlugin {

    @Override
    public void register(@NonNull IWailaCommonRegistration registration) {
        registration.registerItemStorage(MachineInventoryProvider.INSTANCE, DevourerChestBlockEntity.class);
        registration.registerItemStorage(MachineInventoryProvider.INSTANCE, CosmicNeutroniumEssentiaSmelteryBlockEntity.class);
        registration.registerItemStorage(MachineInventoryProvider.INSTANCE, HalahalaUrnBlockEntity.class);
        registration.registerBlockDataProvider(FurnaceProvider.INSTANCE, NineRealmsFurnaceBlock.class);
        registration.registerBlockDataProvider(FurnaceProvider.INSTANCE, FurnaceWallBlock.class);
        registration.registerBlockDataProvider(OriginJarComponentProvider.INSTANCE, OriginJarBlock.class);
        registration.registerBlockDataProvider(AnchorProgressProvider.INSTANCE, BlockNode.class);
        registration.registerBlockDataProvider(AnchorProgressProvider.INSTANCE, com.beiwu.arcaneterminus.block.NodeAnchorBlock.class);
        registration.registerBlockDataProvider(HalahalaUrnProvider.INSTANCE, HalahalaUrnBlock.class);
        registration.registerBlockDataProvider(InfinitusCollectorProvider.INSTANCE, InfinitusCollectorBlock.class);
    }

    @Override
    public void registerClient(@NonNull IWailaClientRegistration registration) {
        registration.registerItemStorageClient(MachineInventoryProvider.INSTANCE);
        registration.addTooltipCollectedCallback((box, accessor) -> {
            if (!(accessor instanceof BlockAccessor block)) return;
            if (block.getBlock() == ATBlocks.NINE_REALMS_FURNACE.get() || block.getBlock() instanceof FurnaceWallBlock) {
                box.getTooltip().replace(JadeIds.CORE_OBJECT_NAME, IThemeHelper.get().title(block.getBlock().getName()));
                box.getTooltip().remove(BlockDetailsDataProvider.UID);
                box.getTooltip().remove(JadeIds.UNIVERSAL_ITEM_STORAGE);
            } else if (block.getBlock() instanceof InfinitusCollectorBlock) {
                var storage = box.getTooltip().get(JadeIds.UNIVERSAL_ITEM_STORAGE);
                if (storage.size() == 2 && storage.get(1) instanceof ITextElement) {
                    var icon = storage.getFirst();
                    icon.size(icon.getSize().add(new Vec2(4, 0)));
                }
            } else if (block.getBlock() instanceof BlockNode) {
                AnchorProgressProvider.filterNodeTooltip(box.getTooltip(), block);
            } else if (block.getBlock() instanceof OriginJarBlock) {
                box.getTooltip().remove(BlockDetailsDataProvider.UID);
            }
        });
        registration.registerBlockComponent(FurnaceProvider.INSTANCE, NineRealmsFurnaceBlock.class);
        registration.registerBlockComponent(FurnaceProvider.INSTANCE, FurnaceWallBlock.class);
        registration.registerBlockComponent(AnchorProgressProvider.INSTANCE, BlockNode.class);
        registration.registerBlockComponent(AnchorProgressProvider.INSTANCE, com.beiwu.arcaneterminus.block.NodeAnchorBlock.class);
        registration.registerBlockComponent(HalahalaUrnProvider.INSTANCE, HalahalaUrnBlock.class);
        registration.registerBlockComponent(OriginJarComponentProvider.INSTANCE, OriginJarBlock.class);
        registration.registerBlockComponent(InfinitusCollectorProvider.INSTANCE, InfinitusCollectorBlock.class);
    }
}
