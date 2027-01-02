package com.beiwu.arcaneterminus.client;

import com.beiwu.arcaneterminus.block.IridescentWhiteHoleBlockEntity;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class WhiteHoleRaycast {
    private WhiteHoleRaycast() {}

    public static BlockHitResult redirect(Level level, Vec3 from, Vec3 to, BlockHitResult original) {
        double limit = original.getType() == net.minecraft.world.phys.HitResult.Type.MISS
                ? Double.MAX_VALUE : original.getLocation().distanceToSqr(from);
        BlockPos bestPos = null;
        Vec3 bestPoint = null;
        double bestDistance = limit;
        var iterator = IridescentWhiteHoleBlockEntity.CLIENT_HOLES.iterator();
        while (iterator.hasNext()) {
            IridescentWhiteHoleBlockEntity hole = iterator.next();
            if (hole.isRemoved() || hole.getLevel() != level) {
                iterator.remove();
                continue;
            }
            BlockPos pos = hole.getBlockPos();
            AABB box = new AABB(pos.getX() - 1, pos.getY() - 1, pos.getZ() - 1,
                    pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2);
            Optional<Vec3> clip = box.clip(from, to);
            if (clip.isEmpty()) continue;
            Vec3 point = clip.get();
            double distance = point.distanceToSqr(from);
            if (distance >= bestDistance) continue;
            bestDistance = distance;
            bestPos = pos;
            bestPoint = point;
        }
        if (bestPos == null) return original;
        Vec3 center = Vec3.atLowerCornerOf(bestPos).add(0.5, 0.5, 0.5);
        Direction direction = Direction.getNearest(
                bestPoint.x - center.x, bestPoint.y - center.y, bestPoint.z - center.z);
        return new BlockHitResult(bestPoint, direction, bestPos, false);
    }
}
