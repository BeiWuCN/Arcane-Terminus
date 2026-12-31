package com.beiwu.arcaneterminus.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;

public final class BlazeGolemNavigation extends GroundPathNavigation {
    public BlazeGolemNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    public static boolean isHot(PathType type) {
        return type == PathType.LAVA || type == PathType.DANGER_FIRE || type == PathType.DAMAGE_FIRE;
    }

    @Override
    protected boolean hasValidPathType(PathType type) {
        return isHot(type) || super.hasValidPathType(type);
    }

    @Override
    public boolean isStableDestination(BlockPos pos) {
        return level.getFluidState(pos).is(FluidTags.LAVA) || super.isStableDestination(pos);
    }
}
