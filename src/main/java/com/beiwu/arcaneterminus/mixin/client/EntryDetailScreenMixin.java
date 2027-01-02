package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import net.minecraft.core.Holder;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanKeys;
import com.leclowndu93150.thaumaturge.client.screen.research.EntryDetailScreen;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import committee.nova.mods.avaritia.init.registry.ModBlocks;
import committee.nova.mods.avaritia.init.registry.ModDataComponents;
import committee.nova.mods.avaritia.init.registry.ModItems;
import committee.nova.mods.avaritia.init.registry.ModRecipeTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntryDetailScreen.class)
public abstract class EntryDetailScreenMixin {
    @Shadow @Final private ResourceLocation entryId;
    @Shadow @Final private Holder<IResearchEntry> entry;
    @Shadow private boolean isComplete;

    @ModifyReturnValue(method = "displayRecipes", at = @At("RETURN"))
    private List<ResourceLocation> arcaneTerminus$completedRecipes(List<ResourceLocation> recipes) {
        if (!isComplete || !ArcaneTerminus.MODID.equals(entryId.getNamespace())) return recipes;
        for (var stage : entry.value().stages()) {
            for (var id : stage.recipes()) {
                if (!recipes.contains(id)) recipes.add(id);
            }
        }
        return recipes;
    }


    @WrapOperation(method = "handleRecipeIngredientClick", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/client/screen/research/EntryDetailScreen;findRecipeProducing(Lnet/minecraft/world/item/Item;)Lnet/minecraft/resources/ResourceLocation;"))
    private @Nullable ResourceLocation arcaneTerminus$singularityRecipe(EntryDetailScreen screen, Item item,
            Operation<ResourceLocation> original, @Local ItemStack hovered) {
        var id = hovered.get(ModDataComponents.SINGULARITY_ID.get());
        if (item != ModItems.singularity.get() || id == null || !ArcaneTerminus.MODID.equals(id.getNamespace())) {
            return original.call(screen, item);
        }
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        for (var holder : level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.COMPRESSOR_RECIPE.get())) {
            var result = holder.value().getResultItem(level.registryAccess());
            if (result.is(item) && id.equals(result.get(ModDataComponents.SINGULARITY_ID.get()))) {
                return holder.id();
            }
        }
        return null;
    }

    @Unique
    private boolean arcaneTerminus$isCollectorScan(ResourceLocation required) {
        return entryId.equals(ArcaneTerminus.identifier("infinitus_collector"))
                && required.equals(ScanKeys.item(ModBlocks.neutron_collector.get().asItem()));
    }

    @Inject(method = "drawPrereqIcon", at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$collectorIcon(GuiGraphics graphics, int x, int y,
                                              ResourceLocation required, CallbackInfo ci) {
        if (!arcaneTerminus$isCollectorScan(required)) return;
        graphics.renderItem(ModBlocks.neutron_collector.toStack(), x, y);
        ci.cancel();
    }

    @WrapOperation(method = "renderResearchPrereqs", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/client/screen/TTTooltips;prereqEntryName(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/network/chat/Component;"))
    private Component arcaneTerminus$collectorHint(ResourceLocation required, Operation<Component> original) {
        if (!arcaneTerminus$isCollectorScan(required)) return original.call(required);
        return Component.translatable("research.arcane_terminus.scan_item", ModBlocks.neutron_collector.get().getName());
    }
}
