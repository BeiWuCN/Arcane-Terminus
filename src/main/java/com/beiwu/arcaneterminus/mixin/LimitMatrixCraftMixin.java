package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.LimitMatrixDrain;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.beiwu.arcaneterminus.registry.ATRecipeSerializers;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import com.leclowndu93150.thaumaturge.content.infusion.EssentiaSources;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionCraftJob;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionInput;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionRecipeMatcher;
import com.leclowndu93150.thaumaturge.content.infusion.InstabilityEvents;
import com.leclowndu93150.thaumaturge.content.infusion.MatrixEnvironment;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionJobRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(BlockEntityInfusionMatrix.class)
public abstract class LimitMatrixCraftMixin {
    @Shadow private float stability;
    @Shadow private InfusionCraftJob job;
    @Shadow @Final private EssentiaSources essentiaSources;
    @Shadow private long craftStartedAt;
    @Unique private LimitMatrixDrain arcaneTerminus$drain;
    @Unique private boolean arcaneTerminus$extraTick;
    @Unique private boolean arcaneTerminus$checkedLight;

    @Unique private boolean arcaneTerminus$returnPearl;

    @ModifyExpressionValue(method = "tryStartCraft", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/infusion/BlockEntityInfusionMatrix;createCraftJob(Lcom/leclowndu93150/thaumaturge/content/infusion/InfusionJobRecipe;Lcom/leclowndu93150/thaumaturge/content/infusion/InfusionInput;Lcom/leclowndu93150/thaumaturge/content/infusion/MatrixEnvironment;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/server/level/ServerLevel;)Lcom/leclowndu93150/thaumaturge/content/infusion/InfusionCraftJob;"))
    private InfusionCraftJob arcaneTerminus$rememberPearl(InfusionCraftJob craft, @Local InfusionJobRecipe recipe) {
        arcaneTerminus$returnPearl = craft != null && craft.ingredients().stream().anyMatch(s -> s.is(ATItems.EXTREMELY_PRIMORDIAL_PEARL))
                && recipe.components().stream().anyMatch(i -> i.test(TTItems.PRIMORDIAL_PEARL.toStack())
                        && i.test(ATItems.EXTREMELY_PRIMORDIAL_PEARL.toStack()));
        return craft;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void arcaneTerminus$savePearl(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        if (job != null && arcaneTerminus$returnPearl) tag.putBoolean("ArcaneTerminusReturnPearl", true);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void arcaneTerminus$loadPearl(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        arcaneTerminus$returnPearl = tag.getBoolean("ArcaneTerminusReturnPearl");
    }

    @ModifyExpressionValue(method = "pullIngredientCycle", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/item/ItemStack;EMPTY:Lnet/minecraft/world/item/ItemStack;", ordinal = 0))
    private ItemStack arcaneTerminus$returnSubstitute(ItemStack empty, @Local ItemStack stack) {
        return arcaneTerminus$returnPearl && stack.is(ATItems.EXTREMELY_PRIMORDIAL_PEARL) ? stack.copyWithCount(1) : empty;
    }

    @Shadow private void tickServer(ServerLevel level) { throw new AssertionError(); }
    @Shadow private boolean catalystStillPresent(ServerLevel level) { throw new AssertionError(); }
    @Shadow private void failCraft(ServerLevel level) { throw new AssertionError(); }

    @Unique
    private boolean arcaneTerminus$isLimit() {
        return ((BlockEntityInfusionMatrix) (Object) this).getBlockState().is(ATBlocks.LIMIT_MATRIX.get());
    }

    @WrapOperation(method = "tryStartCraft", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/infusion/InfusionRecipeMatcher;find(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/player/Player;Lcom/leclowndu93150/thaumaturge/content/infusion/InfusionInput;)Lcom/leclowndu93150/thaumaturge/content/infusion/InfusionRecipeMatcher$Match;"))
    private InfusionRecipeMatcher.Match arcaneTerminus$limitOnlyRecipes(
            ServerLevel level, Player player, InfusionInput input,
            Operation<InfusionRecipeMatcher.Match> original) {
        if (!arcaneTerminus$isLimit()) return original.call(level, player, input);

        InfusionRecipeMatcher.Match locked = null;
        for (var holder : level.getRecipeManager().getAllRecipesFor(ATRecipeSerializers.LIMIT_INFUSION.get())) {
            if (!holder.value().matches(input, level)) continue;
            if (holder.value().doesPassGate(player)) return new InfusionRecipeMatcher.Match(holder, false);
            if (locked == null) locked = new InfusionRecipeMatcher.Match(holder, true);
        }
        var ordinary = original.call(level, player, input);
        if (locked == null || (ordinary != null && !ordinary.locked())) return ordinary;
        return locked;
    }

    @Inject(method = "tickServer", at = @At("HEAD"))
    private void arcaneTerminus$accelerate(ServerLevel level, CallbackInfo ci) {
        if (!arcaneTerminus$isLimit()) return;
        stability = 25.0F;
        if (arcaneTerminus$extraTick) return;
        if (!arcaneTerminus$checkedLight) {
            arcaneTerminus$checkedLight = true;
            var pos = ((BlockEntityInfusionMatrix) (Object) this).getBlockPos();
            if (level.getBrightness(LightLayer.BLOCK, pos) < 15) level.getLightEngine().checkBlock(pos);
        }
        // Advance the original state machine ten steps, including ingredient
        // pull countdowns, rather than rounding its cycle interval.
        arcaneTerminus$extraTick = true;
        try {
            for (int step = 0; step < 9; step++) tickServer(level);
        } finally {
            arcaneTerminus$extraTick = false;
        }
        stability = 25.0F;
    }

    @Inject(method = "drainEssentiaCycle", at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$drainBatch(ServerLevel level, int interval, CallbackInfo ci) {
        if (!arcaneTerminus$isLimit()) return;
        ci.cancel();
        if (job == null) return;
        if (arcaneTerminus$drain == null || !arcaneTerminus$drain.matches(job)) {
            var matrix = (BlockEntityInfusionMatrix) (Object) this;
            arcaneTerminus$drain = new LimitMatrixDrain(matrix, job, craftStartedAt);
        }
        arcaneTerminus$drain.drain(level, essentiaSources);
    }

    @Inject(method = "tickServer", at = @At("RETURN"))
    private void arcaneTerminus$releaseSources(ServerLevel level, CallbackInfo ci) {
        if (arcaneTerminus$drain != null && !arcaneTerminus$drain.matches(job)) arcaneTerminus$drain = null;
    }

    @WrapWithCondition(method = "tickServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;playSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private boolean arcaneTerminus$useServerSound(ServerLevel level, Player player, BlockPos pos,
                                                 SoundEvent sound, SoundSource source, float volume, float pitch) {
        return !arcaneTerminus$isLimit() || sound != TTSounds.INFUSER.get();
    }

    @Inject(method = "craftCycle", at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$keepSafe(ServerLevel level, MatrixEnvironment environment,
                                        int interval, CallbackInfo ci) {
        if (!arcaneTerminus$isLimit()) return;
        stability = 25.0F;
        if (!catalystStillPresent(level)) {
            failCraft(level);
            ci.cancel();
        }
    }

    @Inject(method = "craftCycle", at = @At("RETURN"))
    private void arcaneTerminus$restoreStability(ServerLevel level, MatrixEnvironment environment,
                                                int interval, CallbackInfo ci) {
        if (arcaneTerminus$isLimit()) stability = 25.0F;
    }

    @WrapWithCondition(method = "craftCycle", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/content/infusion/InstabilityEvents;trigger(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Ljava/util/List;F)V"))
    private boolean arcaneTerminus$allowAccidents(ServerLevel level, BlockPos pos, List<BlockPos> pedestals,
                                                float instability) {
        return !arcaneTerminus$isLimit();
    }

    @ModifyConstant(method = "pullIngredientCycle", constant = @Constant(intValue = 5))
    private int arcaneTerminus$ingredientCountdown(int original) {
        return arcaneTerminus$isLimit() ? 2 : original;
    }

    @ModifyExpressionValue(method = "pullIngredientCycle", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item;hasCraftingRemainingItem(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean arcaneTerminus$keepIngredientRemainder(boolean hasRemainder, @Local ItemStack stack) {
        return hasRemainder && !(job != null && job.result().is(ATItems.EXTREMELY_PRIMORDIAL_PEARL.get())
                && stack.is(TTItems.PRIMORDIAL_PEARL.get()));
    }
}
