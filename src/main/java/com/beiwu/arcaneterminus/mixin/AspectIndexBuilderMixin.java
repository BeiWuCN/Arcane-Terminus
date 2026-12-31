package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.aspect.AdditionalItemAspects;
import com.beiwu.arcaneterminus.aspect.BotaniaAspects;
import com.beiwu.arcaneterminus.aspect.SingularityAspects;
import com.leclowndu93150.thaumaturge.api.aspect.AspectDataMaps;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.content.aspect.AspectIndex;
import com.leclowndu93150.thaumaturge.content.aspect.AspectIndexBuilder;
import committee.nova.mods.avaritia.init.registry.ModBlocks;
import committee.nova.mods.avaritia.init.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(AspectIndexBuilder.class)
public abstract class AspectIndexBuilderMixin {
    // Preserve the declared totals before the index divides compressed blocks into smaller units.
    @Inject(method = "collectBase", at = @At("RETURN"))
    private static void arcaneTerminus$preserveCompressionTotals(HolderLookup.Provider registries,
            CallbackInfoReturnable<Map<Item, AspectList>> cir) {
        var base = cir.getReturnValue();
        for (Item block : List.of(ModBlocks.neutron.asItem(), ModBlocks.infinity.asItem(),
                ModBlocks.double_compressed_crafting_table.asItem())) {
            var declared = BuiltInRegistries.ITEM.wrapAsHolder(block).getData(AspectDataMaps.BASE_ASPECTS);
            if (declared != null) {
                base.computeIfPresent(block, (item, capped) -> capped.merge(declared));
            }
        }
    }

    @ModifyArgs(method = "build", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/aspect/AspectIndex;of(Ljava/util/Map;Ljava/util/Map;)Lcom/leclowndu93150/thaumaturge/content/aspect/AspectIndex;"))
    private static void arcaneTerminus$completeIndex(Args args, RecipeManager recipes, HolderLookup.Provider registries) {
        Map<Item, AspectList> resolved = args.get(0);
        AdditionalItemAspects.apply(resolved);
        Item singularity = ModItems.singularity.get();
        AspectList base = resolved.get(singularity);
        Map<Item, List<AspectIndex.Variant>> existing = args.get(1);
        var variants = new HashMap<>(existing);
        if (base != null && !base.isEmpty()) {
            var materials = new ArrayList<>(existing.getOrDefault(singularity, List.of()));
            materials.addAll(SingularityAspects.build(registries, base));
            variants.put(singularity, materials);
        }
        BotaniaAspects.addCreativeTablet(registries, resolved, variants);
        args.set(1, variants);
    }
}
