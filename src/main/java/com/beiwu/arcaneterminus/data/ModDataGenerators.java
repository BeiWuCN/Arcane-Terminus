package com.beiwu.arcaneterminus.data;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.data.lang.EnUsProvider;
import com.beiwu.arcaneterminus.data.lang.ZhCnProvider;
import com.beiwu.arcaneterminus.data.tag.ModBlockTagsProvider;
import com.beiwu.arcaneterminus.data.tag.ModItemTagsProvider;
import com.beiwu.arcaneterminus.registry.ATAspects;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.data.worldgen.aspect.AspectBootstrap;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.Set;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class ModDataGenerators {
    private ModDataGenerators() {}

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        event.createProvider(EnUsProvider::new);
        event.createProvider(ZhCnProvider::new);

        RegistrySetBuilder registries = new RegistrySetBuilder()
                .add(IAspect.REGISTRY_KEY, ctx -> {
                    AspectBootstrap.bootstrap(ctx);
                    ATAspects.bootstrap(ctx);
                });
        event.createDatapackRegistryObjects(registries);

        event.createProvider(SingularityFocusTierProvider::new);
        event.createProvider(ItemAspectsProvider::new);
        event.createProvider(AdditionalItemAspectsProvider::new);
        event.createProvider(ModRecipeProvider::new);
        event.createProvider((output, lookup) -> new net.neoforged.neoforge.common.data.AdvancementProvider(
                output, lookup, event.getExistingFileHelper(), List.of(new WorkshopAdvancements())));
        event.createProvider((output, lookup) -> new ModModelProvider(output, event.getExistingFileHelper()));

        event.createProvider(ModBlockTagsProvider::new);
        event.createProvider(ModItemTagsProvider::new);

        event.createProvider((output, lookupProvider) -> new LootTableProvider(
                output,
                Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(
                        ModBlockLootSubProvider::new, LootContextParamSets.BLOCK)),
                lookupProvider));
    }
}
