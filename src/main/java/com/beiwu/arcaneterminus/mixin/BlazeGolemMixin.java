package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.entity.BlazeGolemNavigation;
import com.beiwu.arcaneterminus.registry.ATGolems;
import com.leclowndu93150.thaumaturge.content.entity.construct.EntityOwnedConstruct;
import com.leclowndu93150.thaumaturge.content.golem.EntityThaumaturgeGolem;
import com.leclowndu93150.thaumaturge.content.golem.GolemProperties;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityThaumaturgeGolem.class)
public abstract class BlazeGolemMixin extends EntityOwnedConstruct {
    protected BlazeGolemMixin(EntityType<? extends EntityOwnedConstruct> type, Level level) {
        super(type, level);
    }

    @Shadow public abstract GolemProperties properties();

    @Unique
    private boolean arcaneTerminus$isBlaze() {
        return entityData != null && properties().material() == ATGolems.BLAZE_CUBE.get();
    }

    @Override
    public boolean fireImmune() {
        return super.fireImmune() || arcaneTerminus$isBlaze();
    }

    @Override
    public boolean canStandOnFluid(FluidState fluid) {
        return fluid.is(FluidTags.LAVA) && arcaneTerminus$isBlaze() || super.canStandOnFluid(fluid);
    }

    @Override
    public float getPathfindingMalus(PathType type) {
        if (BlazeGolemNavigation.isHot(type) && arcaneTerminus$isBlaze()) return 0;
        return super.getPathfindingMalus(type);
    }

    @Inject(method = "createNativeGolemNavigation", at = @At("RETURN"), cancellable = true)
    private void arcaneTerminus$lavaPaths(CallbackInfoReturnable<PathNavigation> cir) {
        if (arcaneTerminus$isBlaze() && cir.getReturnValue().getClass() == GroundPathNavigation.class) {
            cir.setReturnValue(new BlazeGolemNavigation(this, level()));
        }
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void arcaneTerminus$surface(CallbackInfo ci) {
        if (!isInLava() || !arcaneTerminus$isBlaze() || isNoGravity()) return;
        var pos = blockPosition();
        if (!level().getFluidState(pos).is(FluidTags.LAVA)) return;
        fallDistance = 0;
        if (CollisionContext.of(this).isAbove(LiquidBlock.STABLE_SHAPE, pos, true)
                && !level().getFluidState(pos.above()).is(FluidTags.LAVA)) {
            setOnGround(true);
        } else {
            var velocity = getDeltaMovement();
            setDeltaMovement(velocity.x, Math.max(0.12, velocity.y), velocity.z);
        }
    }
}
