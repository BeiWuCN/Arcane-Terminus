package com.beiwu.arcaneterminus.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.client.model.AnimatedBlockItemRenderer;
import com.beiwu.arcaneterminus.client.model.GauntletModels;
import com.beiwu.arcaneterminus.client.model.GauntletPartSprites;
import com.beiwu.arcaneterminus.client.model.LimitFrameConnectedModel;
import com.beiwu.arcaneterminus.client.model.NodeAnchorItemSpecialRenderer;
import com.beiwu.arcaneterminus.client.model.ParadoxPearlRenderer;
import com.beiwu.arcaneterminus.client.render.AegisAnimation;
import com.beiwu.arcaneterminus.client.render.FlowingNeutroniumWandRenderer;
import com.beiwu.arcaneterminus.client.render.blockentity.DevourerChestRenderer;
import com.beiwu.arcaneterminus.client.render.blockentity.HalahalaUrnRenderer;
import com.beiwu.arcaneterminus.client.render.blockentity.IridescentWhiteHoleBlockRenderer;
import com.beiwu.arcaneterminus.client.render.blockentity.NineRealmsFurnaceRenderer;
import com.beiwu.arcaneterminus.client.render.blockentity.NodeAnchorBlockEntityRenderer;
import com.beiwu.arcaneterminus.client.render.blockentity.OriginJarBlockEntityRenderer;
import com.beiwu.arcaneterminus.client.render.entity.CausalityCollapserPearlRenderer;
import com.beiwu.arcaneterminus.client.render.entity.ParadoxBlackHoleRenderer;
import com.beiwu.arcaneterminus.client.screen.CosmicNeutroniumEssentiaSmelteryScreen;
import com.beiwu.arcaneterminus.client.screen.InfinitusCollectorScreen;
import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATEntities;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.beiwu.arcaneterminus.registry.ATMenus;
import com.leclowndu93150.thaumaturge.client.model.JarItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.render.blockentity.JarRenderer;
import com.leclowndu93150.thaumaturge.registry.TTBlockEntities;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = ArcaneTerminus.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class ArcaneTerminusClient {
    @SubscribeEvent
    public static void registerSpriteSources(RegisterSpriteSourceTypesEvent event) {
        event.register(ArcaneTerminus.identifier("gauntlet_parts"), GauntletPartSprites.TYPE);
    }

    @SubscribeEvent
    public static void registerAegisDecoration(RegisterItemDecorationsEvent event) {
        event.register(ATItems.AEGIS_GIRDLE.get(), (graphics, font, stack, x, y) -> {
            AegisAnimation.renderSlot(graphics, stack, x, y);
            return false;
        });
    }

    @SubscribeEvent
    public static void registerAegisLayer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, ArcaneTerminus.identifier("aegis_refill"),
                (graphics, delta) -> AegisAnimation.renderHud(graphics));
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(FlowingNeutroniumWandRenderer::register);
    }

    @SubscribeEvent
    public static void onRegisterModels(ModelEvent.RegisterAdditional event) {
        GauntletModels.register(event);
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        LimitFrameConnectedModel.install(event);
        NineRealmsFurnaceRenderer.install(event);
        ParadoxPearlRenderer.install(event);
        AnimatedBlockItemRenderer.install(event);
    }

    public ArcaneTerminusClient(ModContainer container) {
        NeoForge.EVENT_BUS.addListener(
                (ClientPlayerNetworkEvent.LoggingOut event) -> CollectorPage.updateCosts(null));
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                ATEntities.CAUSALITY_COLLAPSER_PEARL.get(), CausalityCollapserPearlRenderer::new);
        event.registerEntityRenderer(ATEntities.PARADOX_BLACK_HOLE.get(), ParadoxBlackHoleRenderer::new);
        event.registerBlockEntityRenderer(ATBlockEntities.DEVOURER_CHEST.get(), context -> new DevourerChestRenderer());
        event.registerBlockEntityRenderer(TTBlockEntities.INFERNAL_FURNACE.get(), NineRealmsFurnaceRenderer::new);
        event.registerBlockEntityRenderer(ATBlockEntities.HALAHALA_URN.get(), HalahalaUrnRenderer::new);
        event.registerBlockEntityRenderer(ATBlockEntities.NODE_ANCHOR.get(), NodeAnchorBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ATBlockEntities.ESSENTIA_JAR.get(),
                JarRenderer::new);
        event.registerBlockEntityRenderer(ATBlockEntities.ORIGIN_JAR.get(), OriginJarBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ATBlockEntities.IRIDESCENT_WHITE_HOLE.get(), IridescentWhiteHoleBlockRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterSpecialModels(RegisterClientExtensionsEvent event) {
        event.registerItem(renderer(new JarItemSpecialRenderer()),
                ATItems.CRYSTAL_MATRIX_JAR.get(), ATItems.NEUTRONIUM_JAR.get(), ATItems.INFINITY_JAR.get());
        event.registerItem(renderer(new AnimatedBlockItemRenderer()),
                ATItems.ORIGIN_JAR.get(), ATItems.IRIDESCENT_WHITE_HOLE.get(), ATItems.NINE_REALMS_FURNACE.get(),
                ATItems.DEVOURER_CHEST.get());
        event.registerItem(renderer(new NodeAnchorItemSpecialRenderer()), ATItems.NODE_ANCHOR.get());
        event.registerItem(renderer(new ParadoxPearlRenderer()), ATItems.CAUSALITY_COLLAPSER_PEARL.get());
    }

    private static IClientItemExtensions renderer(BlockEntityWithoutLevelRenderer renderer) {
        return new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return renderer;
            }
        };
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(
                ATMenus.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY.get(), CosmicNeutroniumEssentiaSmelteryScreen::new);
        event.register(
                ATMenus.INFINITUS_COLLECTOR.get(), InfinitusCollectorScreen::new);
    }
}
