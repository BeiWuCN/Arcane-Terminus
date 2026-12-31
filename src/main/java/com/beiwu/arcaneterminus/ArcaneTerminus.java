package com.beiwu.arcaneterminus;

import committee.nova.mods.avaritia.init.registry.ModItems;
import net.minecraft.util.Unit;
import com.beiwu.arcaneterminus.advancement.GolemMaterialPredicate;
import com.beiwu.arcaneterminus.config.ATClientConfigs;
import com.beiwu.arcaneterminus.config.ATCommonConfigs;
import com.beiwu.arcaneterminus.config.ATServerConfigs;
import com.beiwu.arcaneterminus.item.AegisGirdleItem;
import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATCreativeModeTabs;
import com.beiwu.arcaneterminus.registry.ATDataComponents;
import com.beiwu.arcaneterminus.registry.ATEntities;
import com.beiwu.arcaneterminus.registry.ATGolems;
import com.beiwu.arcaneterminus.registry.ATCriteria;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.beiwu.arcaneterminus.registry.ATLootConditions;
import com.beiwu.arcaneterminus.registry.ATMenus;
import com.beiwu.arcaneterminus.registry.ATRecipeSerializers;
import com.beiwu.arcaneterminus.registry.ATWandParts;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaCapabilities;
import com.leclowndu93150.thaumaturge.registry.TTBlockEntities;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.slf4j.Logger;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
@Mod(ArcaneTerminus.MODID)
public final class ArcaneTerminus {
    public static final String MODID = "arcane_terminus";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ArcaneTerminus(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, ATCommonConfigs.COMMON.build());
        modContainer.registerConfig(ModConfig.Type.CLIENT, ATClientConfigs.CLIENT.build());
        modContainer.registerConfig(ModConfig.Type.SERVER, ATServerConfigs.SPEC);

        // Resolve IDs already stored in chunks and inventories before the rename.
        var oldWhiteHoleId = identifier("rainbow_black_hole");
        ATBlocks.BLOCKS.addAlias(oldWhiteHoleId, ATBlocks.IRIDESCENT_WHITE_HOLE.getId());
        ATItems.ITEMS.addAlias(oldWhiteHoleId, ATItems.IRIDESCENT_WHITE_HOLE.getId());
        ATBlockEntities.BLOCK_ENTITIES.addAlias(oldWhiteHoleId, ATBlockEntities.IRIDESCENT_WHITE_HOLE.getId());

        ATCreativeModeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        modEventBus.addListener(ATCreativeModeTabs::addGauntlets);
        ATDataComponents.COMPONENTS.register(modEventBus);
        ATItems.ITEMS.register(modEventBus);
        ATCriteria.TRIGGERS.register(modEventBus);
        ATCriteria.ENTITY_PREDICATES.register(modEventBus);
        ATBlocks.BLOCKS.register(modEventBus);
        ATBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ATBlockEntities.ATTACHMENTS.register(modEventBus);
        ATMenus.MENUS.register(modEventBus);
        ATRecipeSerializers.TYPES.register(modEventBus);
        ATRecipeSerializers.SERIALIZERS.register(modEventBus);
        ATWandParts.CAPS.register(modEventBus);
        ATWandParts.RODS.register(modEventBus);
        ATEntities.ENTITIES.register(modEventBus);
        GolemMaterialPredicate.TYPES.register(modEventBus);
        ATGolems.MATERIALS.register(modEventBus);
        ATGolems.SEALS.register(modEventBus);
        ATLootConditions.LOOT_CONDITIONS.register(modEventBus);
    }

    public static ResourceLocation identifier(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        EssentiaCapabilities.registerConduit(event, ATBlockEntities.MYRIAD_THAUMATORIUM.get(), (tower, face) -> tower);
        EssentiaCapabilities.registerConduit(event, ATBlockEntities.MYRIAD_THAUMATORIUM_TOP.get(), (top, face) -> top);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ATBlockEntities.MYRIAD_THAUMATORIUM.get(),
                (tower, face) -> tower.catalyst());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ATBlockEntities.DEVOURER_CHEST.get(),
                (chest, face) -> chest);
    }

    @SubscribeEvent
    public static void registerBlockEntityVariants(BlockEntityTypeAddBlocksEvent event) {
        event.modify(TTBlockEntities.INFERNAL_FURNACE.get(), ATBlocks.NINE_REALMS_FURNACE.get());
        event.modify(TTBlockEntities.CRUCIBLE.get(), ATBlocks.NEUTRONIUM_CRUCIBLE.get());
        event.modify(TTBlockEntities.ALEMBIC.get(), ATBlocks.NEUTRONIUM_ALEMBIC.get());
        event.modify(TTBlockEntities.INFUSION_MATRIX.get(), ATBlocks.LIMIT_MATRIX.get());
    }

    @SubscribeEvent
    public static void addRelicComponents(ModifyDefaultComponentsEvent event) {
        event.modify(ModItems.infinity_helmet.get(), builder -> builder
                .set(TTDataComponents.GOGGLES_UPGRADE.get(), Unit.INSTANCE)
                .set(TTDataComponents.RUNIC_CHARGE.get(), 100));
        for (var piece : java.util.List.of(ModItems.infinity_chestplate, ModItems.infinity_pants, ModItems.infinity_boots)) {
            event.modify(piece.get(), builder -> builder.set(TTDataComponents.RUNIC_CHARGE.get(), 100));
        }
        event.modify(ATItems.AEGIS_GIRDLE.get(),
                builder -> builder.set(TTDataComponents.RUNIC_CHARGE.get(), AegisGirdleItem.SHIELD_BONUS));
    }
}
