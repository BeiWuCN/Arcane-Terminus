package com.beiwu.arcaneterminus.capabilities;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.item.EssentiaJarItem;
import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.api.aspect.AspectCapabilities;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaCapabilities;
import com.leclowndu93150.thaumaturge.content.essentia.item.ComponentEssentia;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class OriginJarCapabilities {
    private OriginJarCapabilities() {
    }

    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        var jars = ATBlockEntities.ESSENTIA_JAR.get();
        EssentiaCapabilities.registerConduit(event, jars, (jar, face) -> face == null || jar.connectsOn(face) ? jar : null);
        event.registerBlockEntity(EssentiaCapabilities.STORAGE, jars, (jar, face) -> face != null && jar.connectsOn(face) ? jar.storage(face) : null);
        event.registerBlockEntity(AspectCapabilities.CONTAINER, jars, (jar, face) -> jar);
        for (var item : java.util.List.of(ATItems.CRYSTAL_MATRIX_JAR, ATItems.NEUTRONIUM_JAR, ATItems.INFINITY_JAR)) {
            event.registerItem(EssentiaCapabilities.CONTAINER, (stack, ctx) -> ComponentEssentia.jar(stack), item.get());
            event.registerItem(EssentiaCapabilities.ITEM_STORAGE, (stack, ctx) -> EssentiaJarItem.storage(stack), item.get());
        }
        var type = ATBlockEntities.ORIGIN_JAR.get();
        EssentiaCapabilities.registerConduit(event, type, (jar, face) -> jar.releasesOn(face) ? jar : null);
        event.registerBlockEntity(EssentiaCapabilities.STORAGE, type, (jar, face) -> jar.storage(face));
        event.registerBlockEntity(EssentiaCapabilities.ASPECT_QUERY, type, (jar, face) -> jar::getAspects);
        event.registerBlockEntity(AspectCapabilities.CONTAINER, type, (jar, face) -> jar);
    }
}
