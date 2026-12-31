package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.beiwu.arcaneterminus.block.MyriadEssentiaDraw;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.BlockEntityThaumatorium;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.work.NeighbourRing;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.work.RecipeQueue;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.work.RequirementTracker;
import com.leclowndu93150.thaumaturge.content.recipe.crucible.CrucibleRecipe;
import com.leclowndu93150.thaumaturge.serialization.TTNbt;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Mixin(BlockEntityThaumatorium.class)
public abstract class ThaumatoriumMixin {
    @Shadow private boolean heated;
    @Shadow @Final private RecipeQueue queue;
    @Shadow @Final private RequirementTracker requirements;
    @Shadow protected abstract Direction front();
    @Unique private final NeighbourRing arcaneTerminus$ring = new NeighbourRing();
    @Unique private final MyriadEssentiaDraw arcaneTerminus$draw = new MyriadEssentiaDraw();
    @Unique private ItemStack arcaneTerminus$unmatched = ItemStack.EMPTY;
    @Unique private long arcaneTerminus$retryAt;
    @Unique private static final int ARCANE_TERMINUS_MATRIX_CAPACITY = 512;
    @Unique private static final String ARCANE_TERMINUS_ARCHIVE = "arcane_terminus:archived_recipes";
    @Unique private final List<ResourceLocation> arcaneTerminus$archive = new ArrayList<>();

    @WrapOperation(method = "refresh", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/essentia/thaumatorium/work/RecipeQueue;resize(I)Z"))
    private boolean arcaneTerminus$resize(RecipeQueue recipes, int capacity, Operation<Boolean> original) {
        var ids = recipes.ids();
        int previous = recipes.capacity();
        if (previous >= ARCANE_TERMINUS_MATRIX_CAPACITY && ids.size() > capacity) {
            arcaneTerminus$archive.addAll(0, ids.subList(capacity, ids.size()));
        }
        boolean trimmed = original.call(recipes, capacity);
        if (capacity > previous && capacity >= ARCANE_TERMINUS_MATRIX_CAPACITY && !arcaneTerminus$archive.isEmpty()) {
            var existing = new HashSet<>(ids);
            int restored = 0;
            while (!recipes.isFull() && restored < arcaneTerminus$archive.size()) {
                var id = arcaneTerminus$archive.get(restored++);
                if (existing.add(id)) recipes.add(id);
            }
            arcaneTerminus$archive.subList(0, restored).clear();
        }
        arcaneTerminus$unmatched = ItemStack.EMPTY;
        return trimmed;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void arcaneTerminus$saveArchive(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        if (!arcaneTerminus$archive.isEmpty()) {
            TTNbt.store(tag, ARCANE_TERMINUS_ARCHIVE, ResourceLocation.CODEC.listOf(), registries, arcaneTerminus$archive);
        }
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void arcaneTerminus$loadArchive(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        arcaneTerminus$archive.clear();
        if (tag.contains(ARCANE_TERMINUS_ARCHIVE)) {
            TTNbt.read(tag, ARCANE_TERMINUS_ARCHIVE, ResourceLocation.CODEC.listOf(), registries)
                    .ifPresent(arcaneTerminus$archive::addAll);
        }
    }

    @Inject(method = "toggleRecipe", at = @At("HEAD"))
    private void arcaneTerminus$invalidateMatch(CallbackInfo ci) {
        arcaneTerminus$unmatched = ItemStack.EMPTY;
    }

    @ModifyExpressionValue(method = "work", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/essentia/thaumatorium/BlockEntityThaumatorium;catalystStack()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack arcaneTerminus$skipUnmatched(ItemStack stack, ServerLevel level, BlockPos pos) {
        if (queue.capacity() < 32 || stack.isEmpty()) return stack;
        if (level.getGameTime() < arcaneTerminus$retryAt && ItemStack.matches(stack, arcaneTerminus$unmatched)) {
            return ItemStack.EMPTY;
        }
        return stack;
    }

    @Inject(method = "adoptFirstFit", at = @At("RETURN"))
    private void arcaneTerminus$rememberMiss(ServerLevel level, ItemStack stack,
            CallbackInfoReturnable<CrucibleRecipe> result) {
        if (queue.capacity() < 32) return;
        arcaneTerminus$unmatched = result.getReturnValue() == null ? stack.copy() : ItemStack.EMPTY;
        arcaneTerminus$retryAt = level.getGameTime() + 20;
    }

    @Unique
    private boolean arcaneTerminus$isMyriad() {
        return ((BlockEntityThaumatorium) (Object) this).getBlockState().is(ATBlocks.MYRIAD_THAUMATORIUM.get());
    }

    @Inject(method = "refresh", at = @At("RETURN"))
    private void arcaneTerminus$crucibleHeat(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        if (arcaneTerminus$isMyriad()) heated = level.getBlockState(pos.below()).is(ATBlocks.NEUTRONIUM_CRUCIBLE.get());
    }

    @ModifyExpressionValue(method = "refresh", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/essentia/thaumatorium/work/RecipeQueue;capacityFor(I)I"))
    private int arcaneTerminus$capacity(int normal, ServerLevel level, BlockPos pos) {
        var ring = arcaneTerminus$ring;
        boolean incomplete = false;
        int matrices = 0;
        Direction face = front();
        for (int i = 0; i < ring.slots(); i++) {
            if (!ring.aim(pos, face, i)) continue;
            if (!level.isLoaded(ring.pos())) {
                incomplete = true;
                continue;
            }
            var state = level.getBlockState(ring.pos());
            if (state.is(ATBlocks.ERUDITE_MATRIX.get())
                    && state.getValue(BlockStateProperties.FACING) == ring.side().getOpposite()) matrices++;
        }
        int base = matrices > 0 ? matrices * ARCANE_TERMINUS_MATRIX_CAPACITY
                : arcaneTerminus$isMyriad() ? 32 : RecipeQueue.BASE_CAPACITY;
        int capacity = base + normal - RecipeQueue.BASE_CAPACITY;
        return incomplete ? Math.max(capacity, queue.capacity()) : capacity;
    }

    @WrapOperation(method = "toggleRecipe", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/essentia/thaumatorium/work/RecipeQueue;add(Lnet/minecraft/resources/ResourceLocation;)V"))
    private void arcaneTerminus$rememberFirst(RecipeQueue recipes, ResourceLocation id, Operation<Void> original) {
        arcaneTerminus$archive.remove(id);
        if (arcaneTerminus$isMyriad()) recipes.ids().addFirst(id);
        else original.call(recipes, id);
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/essentia/thaumatorium/work/ThaumatoriumScheduler;workDue()Z"))
    private boolean arcaneTerminus$fastWork(boolean due) {
        return due || arcaneTerminus$isMyriad() && !queue.isEmpty();
    }

    @ModifyExpressionValue(method = "work", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/essentia/thaumatorium/work/RequirementTracker;firstUnmet()Lnet/minecraft/core/Holder;"))
    private Holder<IAspect> arcaneTerminus$fillRecipe(Holder<IAspect> missing, ServerLevel level, BlockPos pos,
                                                       @Local CrucibleRecipe recipe) {
        if (missing == null || !arcaneTerminus$isMyriad()) return missing;
        boolean changed = arcaneTerminus$draw.fill(level, pos, front(), recipe.aspects(), requirements);
        var remaining = requirements.firstUnmet();
        if (changed && remaining != null) ((BlockEntityThaumatorium) (Object) this).setChangedAndSync();
        return remaining;
    }

    @WrapWithCondition(method = "work", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/essentia/thaumatorium/BlockEntityThaumatorium;pullUnit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Holder;)V"))
    private boolean arcaneTerminus$ordinaryDraw(BlockEntityThaumatorium machine, ServerLevel level, BlockPos pos,
                                                Holder<IAspect> aspect) {
        return !arcaneTerminus$isMyriad();
    }
}
