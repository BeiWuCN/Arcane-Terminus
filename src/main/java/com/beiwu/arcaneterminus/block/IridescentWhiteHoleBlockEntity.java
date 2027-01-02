package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.network.WhiteHoleSettings;
import com.beiwu.arcaneterminus.entity.CausalityCollapserPearlEntity;
import com.beiwu.arcaneterminus.registry.ATCriteria;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATGolems;
import com.leclowndu93150.thaumaturge.content.golem.EntityThaumaturgeGolem;
import committee.nova.mods.avaritia.common.item.tools.InfinityArmorItem;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class IridescentWhiteHoleBlockEntity extends BlockEntity {
    private static final double REPULSION_RADIUS = 9.0;
    private static final double WEAK_REPULSION_RADIUS = 9.0;
    private static final double TOTAL_REPULSION_RADIUS = REPULSION_RADIUS + WEAK_REPULSION_RADIUS;

    private UUID owner;
    private WhiteHoleSettings display = WhiteHoleSettings.DEFAULT;

    public static java.util.function.Consumer<IridescentWhiteHoleBlockEntity> clientTracker;
    public static final Set<IridescentWhiteHoleBlockEntity> CLIENT_HOLES = new LinkedHashSet<>();

    public IridescentWhiteHoleBlockEntity(BlockPos pos, BlockState state) {
        super(ATBlockEntities.IRIDESCENT_WHITE_HOLE.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && level.isClientSide()) {
            CLIENT_HOLES.add(this);
            if (clientTracker != null) clientTracker.accept(this);
        }
    }

    @Override
    public void setRemoved() {
        if (level != null && level.isClientSide()) CLIENT_HOLES.remove(this);
        super.setRemoved();
    }

    public void assignOwner(Player player) {
        if (!(level instanceof ServerLevel server)) return;
        owner = player.getUUID();
        setChanged();
        refresh(server);
    }

    public WhiteHoleSettings settings() {
        return level instanceof ServerLevel server ? WhiteHoleSettings.forOwner(server, owner) : display;
    }

    private void refresh(ServerLevel server) {
        var current = settings();
        if (current.equals(display)) return;
        display = current;
        server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (owner != null) tag.putUUID("Owner", owner);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        display = WhiteHoleSettings.read(tag);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        settings().write(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    static boolean immune(Entity entity) {
        return entity instanceof LivingEntity living && wearsInfinityArmor(living)
                || entity instanceof EntityThaumaturgeGolem golem && golem.properties().material() == ATGolems.INFINITY.get();
    }

    public static void repelEntities(Level level, BlockPos pos, BlockState state, IridescentWhiteHoleBlockEntity hole) {
        if (level instanceof ServerLevel server && hole.owner != null) hole.refresh(server);
        Vec3 center = Vec3.atCenterOf(pos);
        AABB area = AABB.ofSize(center, 2 * TOTAL_REPULSION_RADIUS, 2 * TOTAL_REPULSION_RADIUS, 2 * TOTAL_REPULSION_RADIUS);
        for (Entity entity : level.getEntities((Entity) null, area, Entity::isAlive)) {
            Vec3 offset = entity.getBoundingBox().getCenter().subtract(center);
            double distance = offset.length();
            if (entity.isSpectator() || distance > TOTAL_REPULSION_RADIUS) {
                continue;
            }
            if (immune(entity)) continue;
            Vec3 direction = distance < 0.001 ? new Vec3(0, 1, 0) : offset.scale(1.0 / distance);
            double radial = entity.getDeltaMovement().dot(direction);
            double impulse;
            if (distance > REPULSION_RADIUS) {
                double strength = (TOTAL_REPULSION_RADIUS - distance) / WEAK_REPULSION_RADIUS;
                impulse = 0.025 * strength * strength;
            } else {
                double speed = 1.25 + 1.25 * (1.0 - distance / REPULSION_RADIUS);
                impulse = speed - radial - Math.min(0, radial);
                if (radial < 0 && entity instanceof CausalityCollapserPearlEntity pearl
                        && pearl.getOwner() instanceof ServerPlayer player) {
                    ATCriteria.REBOUND.get().trigger(player);
                }
            }
            if (impulse > 0) {
                entity.push(direction.x * impulse, direction.y * impulse, direction.z * impulse);
                if (entity instanceof Player || entity instanceof CausalityCollapserPearlEntity) {
                    entity.hurtMarked = true;
                }
            }
        }
    }

    private static boolean wearsInfinityArmor(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof InfinityArmorItem
                || entity.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof InfinityArmorItem
                || entity.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof InfinityArmorItem
                || entity.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof InfinityArmorItem;
    }
}
