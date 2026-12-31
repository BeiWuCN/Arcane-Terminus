package com.beiwu.arcaneterminus.event;

import com.beiwu.arcaneterminus.compat.ClaimProtection;
import com.beiwu.arcaneterminus.block.IridescentWhiteHoleBlockEntity;
import net.neoforged.neoforge.common.util.TriState;
import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.config.ATServerConfigs;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATCriteria;
import com.beiwu.arcaneterminus.registry.ATDamageTypes;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class OriginJarRelease {
    private static boolean protectedChunk(ServerLevel level, ChunkPos chunk) {
        return ATServerConfigs.ORIGIN_JAR_RESPECT_CLAIMS.get() && ClaimProtection.isClaimed(level, chunk);
    }
    private static final ThreadLocal<ReleaseBlast> PENDING_BLAST = new ThreadLocal<>();
    private static final ExplosionDamageCalculator DAMAGE_CALCULATOR = new ExplosionDamageCalculator() {
        @Override
        public float getEntityDamageAmount(Explosion explosion, Entity entity) {
            return entity == null ? 0.0F : ATServerConfigs.ORIGIN_JAR_ENTITY_DAMAGE.get().floatValue();
        }
    };

    private OriginJarRelease() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        var player = event.getEntity();
        var level = event.getLevel();
        BlockPos pos = event.getPos();
        if (event.getUseBlock() == TriState.FALSE || event.getUseItem() == TriState.FALSE
                || !player.isCrouching() || player.isSpectator() || !player.mayBuild()
                || !(event.getItemStack().getItem() instanceof ItemWand)
                || !level.getBlockState(pos).is(ATBlocks.ORIGIN_JAR.get())
                || !level.mayInteract(player, pos)) return;

        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
        event.setCanceled(true);
        if (!(level instanceof ServerLevel server)) return;
        if (protectedChunk(server, new ChunkPos(pos))) return;
        if (!server.setBlockAndUpdate(pos, ATBlocks.IRIDESCENT_WHITE_HOLE.get().defaultBlockState())) return;
        if (server.getBlockEntity(pos) instanceof IridescentWhiteHoleBlockEntity hole) hole.assignOwner(player);
        if (player instanceof ServerPlayer user) ATCriteria.RELEASE.get().trigger(user);

        releaseBlast(server, pos);
    }

    private static void releaseBlast(ServerLevel level, BlockPos pos) {
        Vec3 center = Vec3.atCenterOf(pos);
        int explosionPower = ATServerConfigs.ORIGIN_JAR_EXPLOSION_POWER.getAsInt();
        int blastRadius = ATServerConfigs.ORIGIN_JAR_BLAST_RADIUS.getAsInt();
        int blastFringe = ATServerConfigs.ORIGIN_JAR_BLAST_FRINGE.getAsInt();
        float entityDamage = ATServerConfigs.ORIGIN_JAR_ENTITY_DAMAGE.get().floatValue();
        ReleaseBlast previous = PENDING_BLAST.get();
        PENDING_BLAST.set(new ReleaseBlast(level, pos));
        try {
            DamageSource trueDamage = level.damageSources().source(ATDamageTypes.TRUE_DAMAGE);
            Explosion explosion = level.explode(null, trueDamage, DAMAGE_CALCULATOR, center.x, center.y, center.z,
                    explosionPower, false, Level.ExplosionInteraction.BLOCK);
            if (PENDING_BLAST.get() != null) return;
            spreadFlux(level, pos, Math.max(4, (blastRadius + blastFringe + 15) / 16));
            damageOuterEntities(level, center, explosion, trueDamage, explosionPower, blastRadius, blastFringe, entityDamage);
            OriginJarBlastJob.enqueue(level, pos, blastRadius, blastFringe);
        } finally {
            if (previous == null) PENDING_BLAST.remove();
            else PENDING_BLAST.set(previous);
        }
    }

    private static void damageOuterEntities(ServerLevel level, Vec3 center, Explosion explosion, DamageSource damageSource,
                                            int explosionPower, int blastRadius, int blastFringe, float entityDamage) {
        double innerRadius = explosionPower * 2.0;
        double outerRadius = blastRadius + blastFringe;
        double outerRadiusSquared = outerRadius * outerRadius;
        AABB bounds = new AABB(
                center.x - outerRadius, center.y - outerRadius, center.z - outerRadius,
                center.x + outerRadius, center.y + outerRadius, center.z + outerRadius);
        for (Entity entity : level.getEntitiesOfClass(Entity.class, bounds)) {
            if (entity == null || !entity.isAlive() || entity.isSpectator()) continue;
            double distanceSquared = entity.distanceToSqr(center);
            if (distanceSquared <= innerRadius * innerRadius || distanceSquared > outerRadiusSquared) continue;
            if (entity.ignoreExplosion(explosion) || protectedChunk(level, entity.chunkPosition())) continue;
            entity.hurt(damageSource, entityDamage);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void shapeReleaseBlast(ExplosionEvent.Detonate event) {
        ReleaseBlast blast = PENDING_BLAST.get();
        if (blast == null || event.getLevel() != blast.level()
                || !event.getExplosion().center().equals(Vec3.atCenterOf(blast.pos()))) return;
        PENDING_BLAST.remove();
        event.getAffectedBlocks().clear();
        event.getAffectedEntities().removeIf(entity -> protectedChunk(blast.level(), entity.chunkPosition()));
    }

    private static void spreadFlux(ServerLevel level, BlockPos pos, int radius) {
        ChunkPos center = new ChunkPos(pos);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                ChunkPos chunk = new ChunkPos(center.x + dx, center.z + dz);
                if (level.getChunkSource().getChunkNow(chunk.x, chunk.z) == null || protectedChunk(level, chunk)) continue;
                int ring = Math.max(Math.abs(dx), Math.abs(dz));
                AuraHelper.addFlux(level, new BlockPos(chunk.getMiddleBlockX(), pos.getY(), chunk.getMiddleBlockZ()),
                        1600.0F - 1200.0F * ring / radius);
            }
        }
    }

    private record ReleaseBlast(ServerLevel level, BlockPos pos) {}
}
