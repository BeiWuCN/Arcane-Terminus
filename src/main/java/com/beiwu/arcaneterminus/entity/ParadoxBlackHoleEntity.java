package com.beiwu.arcaneterminus.entity;

import com.beiwu.arcaneterminus.compat.ClaimProtection;
import com.beiwu.arcaneterminus.registry.ATDamageTypes;
import committee.nova.mods.avaritia.common.entity.BlackHoleLifecycle;
import committee.nova.mods.avaritia.common.entity.GapingVoidEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public final class ParadoxBlackHoleEntity extends GapingVoidEntity {
    public static final int LIFETIME = BlackHoleLifecycle.ACTIVE_TICKS + BlackHoleLifecycle.EVAPORATION_TICKS;
    private static final EntityDataAccessor<Integer> MASS =
            SynchedEntityData.defineId(ParadoxBlackHoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> CRATER_RADIUS =
            SynchedEntityData.defineId(ParadoxBlackHoleEntity.class, EntityDataSerializers.FLOAT);
    private static final int MAX_MASS = 64;
    private static final float CORE_DAMAGE = 2_000_000_000.0F;
    private static final double CORE_CONTACT_RADIUS = 0.65;

    private final ParadoxConsumption consumption = new ParadoxConsumption(this);
    private float coreGrowth;
    private float previousCoreGrowth;
    private float diskGrowth;
    private float previousDiskGrowth;
    private UUID casterId;
    private boolean fromRift;

    public ParadoxBlackHoleEntity(EntityType<? extends ParadoxBlackHoleEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MASS, 0);
        builder.define(CRATER_RADIUS, 0.0F);
    }

    public void setCraterRadius(float radius) {
        entityData.set(CRATER_RADIUS, Mth.clamp(radius, 0.0F, 32.0F));
    }

    public float craterRadius() {
        return entityData.get(CRATER_RADIUS);
    }

    public void formFromRift() {
        fromRift = true;
        setCraterRadius(ParadoxConsumption.RIFT_RADIUS);
    }

    public void prepareCrater(Vec3 center) {
        consumption.prepare(center);
    }

    @Override
    public void setUser(LivingEntity user) {
        super.setUser(user);
        casterId = user == null ? null : user.getUUID();
    }

    public void absorb(int mass) {
        if (!level().isClientSide && getAge() < LIFETIME) {
            entityData.set(MASS, Math.min(MAX_MASS, entityData.get(MASS) + mass));
        }
    }

    @Override
    public void tick() {
        int age = getAge();
        if (level() instanceof ServerLevel server) {
            if (age < LIFETIME) {
                if (!fromRift) consumption.tick(server, age);
                pullLivingEntities(server);
            }
            super.tick();
            if (!fromRift && getRemovalReason() == RemovalReason.DISCARDED) {
                consumption.createNode(server);
            }
            return;
        }
        super.tick();
        if (level().isClientSide) {
            float target = entityData.get(MASS) / (float) MAX_MASS;
            previousCoreGrowth = coreGrowth;
            previousDiskGrowth = diskGrowth;
            coreGrowth = Mth.lerp(0.10F, coreGrowth, target);
            diskGrowth = Mth.lerp(0.24F, diskGrowth, target);
        }
    }

    private void pullLivingEntities(ServerLevel level) {
        double radius = craterRadius() * 2.0;
        if (radius <= 0.0) return;
        Vec3 center = position();
        AABB range = new AABB(center, center).inflate(radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, range,
                living -> living.isAlive() && !living.isSpectator()
                        && !ClaimProtection.isClaimed(level, living.chunkPosition())
                        && (!(living instanceof Player player) || !player.isCreative()))) {
            AABB bounds = target.getBoundingBox();
            Vec3 towardCenter = center.subtract(bounds.getCenter());
            double distance = towardCenter.length();
            if (distance > radius) continue;

            double dx = center.x - Mth.clamp(center.x, bounds.minX, bounds.maxX);
            double dy = center.y - Mth.clamp(center.y, bounds.minY, bounds.maxY);
            double dz = center.z - Mth.clamp(center.z, bounds.minZ, bounds.maxZ);
            if (dx * dx + dy * dy + dz * dz <= CORE_CONTACT_RADIUS * CORE_CONTACT_RADIUS) {
                var caster = casterId == null ? null : level.getEntity(casterId);
                var damage = damageSources().source(ATDamageTypes.TRUE_DAMAGE, this, caster);
                boolean hit = target instanceof EnderDragon dragon
                        ? dragon.hurt(dragon.head, damage, CORE_DAMAGE)
                        : target.hurt(damage, CORE_DAMAGE);
                if (hit) absorb(4);
                continue;
            }

            double speed = Math.min(distance, 0.85 + 1.65 * (1.0 - distance / radius));
            target.setDeltaMovement(towardCenter.scale(speed / distance));
            target.hasImpulse = true;
            if (target instanceof Player) target.hurtMarked = true;
        }
    }

    public float coreGrowth(float partialTick) {
        return Mth.lerp(partialTick, previousCoreGrowth, coreGrowth);
    }

    public float diskGrowth(float partialTick) {
        return Mth.lerp(partialTick, previousDiskGrowth, diskGrowth);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        casterId = tag.hasUUID("ParadoxCaster") ? tag.getUUID("ParadoxCaster") : null;
        entityData.set(MASS, Mth.clamp(tag.getInt("ParadoxMass"), 0, MAX_MASS));
        setCraterRadius(tag.contains("CraterRadius", Tag.TAG_ANY_NUMERIC)
                ? tag.getFloat("CraterRadius") : tag.getFloat("ImpactRadius") * 0.65F);
        fromRift = tag.getBoolean("ParadoxFromRift");
        if (!fromRift) consumption.load(tag);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (casterId != null) tag.putUUID("ParadoxCaster", casterId);
        tag.putInt("ParadoxMass", entityData.get(MASS));
        tag.putFloat("CraterRadius", craterRadius());
        if (fromRift) tag.putBoolean("ParadoxFromRift", true);
        else consumption.save(tag);
    }
}
