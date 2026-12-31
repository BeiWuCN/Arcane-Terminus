package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.registry.ATItems;
import committee.nova.mods.avaritia.common.crafting.input.ExtremeSmithingRecipeInput;
import committee.nova.mods.avaritia.common.crafting.recipe.ExtremeSmithingRecipe;
import committee.nova.mods.avaritia.init.registry.ModBlocks;
import committee.nova.mods.avaritia.init.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExtremeSmithingRecipe.class)
public abstract class InfinitusCollectorSmithingMixin {
    @Shadow @Final public ItemStack result;

    @Inject(method = "matches(Lcommittee/nova/mods/avaritia/common/crafting/input/ExtremeSmithingRecipeInput;Lnet/minecraft/world/level/Level;)Z",
            at = @At("RETURN"), cancellable = true)
    private void arcaneTerminus$checkCollectorSlots(ExtremeSmithingRecipeInput input, Level level,
                                                  CallbackInfoReturnable<Boolean> callback) {
        if (!callback.getReturnValueZ()) {
            return;
        }
        // The menu supplies additions in right, top, bottom order.
        if (result.is(ATItems.INFINITUS_COLLECTOR) && input.base().is(ModBlocks.neutron_collector.get().asItem())) {
            callback.setReturnValue(input.addition1().is(ATItems.LIMIT_FRAME)
                    && input.addition2().is(ATItems.EXTREMELY_PRIMORDIAL_PEARL)
                    && input.addition3().is(ModItems.full_matter_cluster));
        } else if (result.is(ATItems.INFINITUS_COLLECTOR_COMPACT) && input.base().is(ATItems.INFINITUS_COLLECTOR)) {
            callback.setReturnValue(input.addition1().is(ATItems.INFINITUS_CRYSTAL)
                    && input.addition2().is(ModBlocks.crystal_matrix.get().asItem())
                    && input.addition3().is(ATItems.LIMIT_ALCHEMICAL_CONSTRUCT));
        } else if (result.is(ATItems.INFINITUS_COLLECTOR_DENSE) && input.base().is(ATItems.INFINITUS_COLLECTOR_COMPACT)) {
            callback.setReturnValue(input.addition1().is(ATItems.INFINITUS_CRYSTAL)
                    && input.addition2().is(ModBlocks.infinity.get().asItem())
                    && input.addition3().is(ATItems.LIMIT_ALCHEMICAL_CONSTRUCT));
        } else if (result.is(ATItems.INFINITUS_COLLECTOR_ENDLESS) && input.base().is(ATItems.INFINITUS_COLLECTOR_DENSE)) {
            callback.setReturnValue(input.addition1().is(ATItems.LIMIT_ALCHEMICAL_CONSTRUCT)
                    && input.addition2().is(ATItems.PULVIS_PHILOSOPHORUM)
                    && input.addition3().is(ATItems.IRIDESCENT_WHITE_HOLE));
        }
    }
}
