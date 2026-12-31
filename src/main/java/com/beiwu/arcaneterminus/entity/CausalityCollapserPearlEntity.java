package com.beiwu.arcaneterminus.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.level.ChunkPos;
import com.beiwu.arcaneterminus.registry.ATCriteria;
import com.beiwu.arcaneterminus.compat.ClaimProtection;
import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.api.interfaces.IFluxRiftCollapsible;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATEntities;
import com.beiwu.arcaneterminus.registry.ATItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import org.jspecify.annotations.NonNull;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public class CausalityCollapserPearlEntity extends ThrowableItemProjectile implements IEntityWithComplexSpawn {
    private static final int STRAIGHT_TICKS = 8;
    private static final int GRAVITY_RAMP_TICKS = 6;
    private static final int FULL_GRAVITY_TICK = STRAIGHT_TICKS + GRAVITY_RAMP_TICKS - 1;
    private static final float EXPLOSION_STRENGTH = 16.0F;
    private static final double RIFT_COLLAPSE_RANGE = 24.0;
    private boolean detonated;
    private final Vec3[] trail = new Vec3[5];
    private int trailLength;
    private int flightTicks;

    public CausalityCollapserPearlEntity(EntityType<? extends CausalityCollapserPearlEntity> type, Level level) {
        super(type, level);
    }

    public CausalityCollapserPearlEntity(Level level, LivingEntity shooter, ItemStack stack) {
        super(ATEntities.CAUSALITY_COLLAPSER_PEARL.get(), shooter, level);
        setItem(stack);
    }

    @Override
    protected @NonNull Item getDefaultItem() {
        return ATItems.CAUSALITY_COLLAPSER_PEARL.get();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void keepParadoxExplosionsVisual(ExplosionEvent.Detonate event) {
        Entity source = event.getExplosion().getDirectSourceEntity();
        if (!event.getLevel().isClientSide
                && (source instanceof CausalityCollapserPearlEntity || source instanceof ParadoxBlackHoleEntity)) {
            if (source instanceof CausalityCollapserPearlEntity pearl) pearl.detonated = true;
            event.getAffectedBlocks().clear();
            event.getAffectedEntities().clear();
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity instanceof IFluxRiftCollapsible ? entity.isAlive() : super.canHitEntity(entity);
    }

    public HitResult includeLiquidHit(HitResult existing) {
        Vec3 start = position();
        BlockPos pos = blockPosition();
        var fluid = level().getFluidState(pos);
        if (!fluid.isEmpty() && start.y < pos.getY() + fluid.getHeight(level(), pos)) {
            return new BlockHitResult(start, Direction.UP, pos, true);
        }
        BlockHitResult hit = level().clip(new ClipContext(start, start.add(getDeltaMovement()),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
        if (hit.getType() != HitResult.Type.MISS && (existing.getType() == HitResult.Type.MISS
                || start.distanceToSqr(hit.getLocation()) < start.distanceToSqr(existing.getLocation()))) {
            return hit;
        }
        return existing;
    }

    @Override
    public void tick() {
        if (flightTicks < FULL_GRAVITY_TICK) flightTicks++;
        if (level().isClientSide) {
            System.arraycopy(trail, 0, trail, 1, trail.length - 1);
            trail[0] = position();
            trailLength = Math.min(trail.length, trailLength + 1);
        }
        super.tick();
    }

    @Override
    protected double getDefaultGravity() {
        // Vanilla applies gravity after moving, setting up the next flight segment.
        double ramp = Math.max(0, flightTicks - STRAIGHT_TICKS + 1) / (double) GRAVITY_RAMP_TICKS;
        return super.getDefaultGravity() * ramp;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("FlightTicks", flightTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        flightTicks = tag.contains("FlightTicks") ? Mth.clamp(tag.getInt("FlightTicks"), 0, FULL_GRAVITY_TICK)
                : FULL_GRAVITY_TICK;
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        buffer.writeByte(flightTicks);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buffer) {
        flightTicks = Math.min(buffer.readUnsignedByte(), FULL_GRAVITY_TICK);
    }

    public int trailLength() { return trailLength; }
    public Vec3 trailPoint(int index) { return trail[index]; }

    @Override
    protected void onHit(@NonNull HitResult hitResult) {
        super.onHit(hitResult);
        if (this.level().isClientSide) {
            return;
        }
        var server = (ServerLevel) level();
        if (hitResult instanceof BlockHitResult hit && getOwner() instanceof Player player
                && ATBlocks.NINE_REALMS_FURNACE.get().collapse(level(), hit, player)) {
            discard();
            return;
        }
        Vec3 voidPos = hitResult.getLocation();
        BlockPos target = hitResult instanceof BlockHitResult hit ? hit.getBlockPos() : BlockPos.containing(voidPos);
        if (ClaimProtection.isClaimed(server, new ChunkPos(target))) {
            discard();
            return;
        }
        server.explode(this, voidPos.x, voidPos.y, voidPos.z, EXPLOSION_STRENGTH, Level.ExplosionInteraction.BLOCK);
        if (!detonated) {
            discard();
            return;
        }
        boolean collapsedRift = false;
        for (Entity entity : server.getEntities(this, new net.minecraft.world.phys.AABB(voidPos, voidPos)
                .inflate(RIFT_COLLAPSE_RANGE), e -> e instanceof IFluxRiftCollapsible)) {
            if (ClaimProtection.isClaimed(server, entity.chunkPosition())) continue;
            if (hitResult instanceof EntityHitResult hit && hit.getEntity() == entity
                    && getOwner() instanceof ServerPlayer player) {
                ATCriteria.RIFT_IMPACT.get().trigger(player);
            }
            if (entity instanceof com.leclowndu93150.thaumaturge.content.entity.EntityFluxRift rift && rift.isCollapsing()) continue;
            collapsedRift = true;
            ((IFluxRiftCollapsible) entity).arcane_terminus$collapse(ParadoxBlackHoleEntity.LIFETIME);
        }
        ParadoxBlackHoleEntity gapingVoid = new ParadoxBlackHoleEntity(ATEntities.PARADOX_BLACK_HOLE.get(), this.level());
        gapingVoid.absorb(4);
        if (getOwner() instanceof LivingEntity shooter) {
            gapingVoid.setUser(shooter);
        }
        gapingVoid.moveTo(voidPos.x, voidPos.y, voidPos.z, this.getYRot(), 0.0F);
        if (collapsedRift) gapingVoid.formFromRift();
        else gapingVoid.prepareCrater(voidPos);
        this.level().addFreshEntity(gapingVoid);
        this.discard();
    }

}
