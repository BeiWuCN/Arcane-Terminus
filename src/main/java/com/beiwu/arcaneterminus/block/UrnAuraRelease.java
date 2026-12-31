package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.network.ATNetwork;
import com.beiwu.arcaneterminus.network.UrnReleasePayload;
import com.beiwu.arcaneterminus.registry.ATDataComponents.UrnFlux;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;

final class UrnAuraRelease {
    private static final float MAX_VIS = 32766F;

    private record Pool(BlockPos pos, float vis) {
        float deposit(double available, int recipients) {
            float target = (float) Math.min(MAX_VIS, vis + available / recipients);
            if ((double) target - vis > available) target = Math.nextDown(target);
            float amount = target - vis;
            // The aura API rounds both the increment and the new balance to float.
            if ((double) (vis + amount) - vis > available) amount = Math.nextDown(amount);
            return amount;
        }
    }

    private UrnAuraRelease() {}

    static UrnFlux spread(ServerLevel level, BlockPos urn, int range, UrnFlux stored) {
        var center = new ChunkPos(urn);
        var pools = new ArrayList<Pool>();
        int directions = 0;
        long whole = stored.whole();
        double fraction = stored.fraction();
        int inner = Math.min(2, range);
        for (int radius = inner; radius <= range && (whole > 0 || fraction > 0); radius++) {
            pools.clear();
            for (int dx = -radius; dx <= radius; dx++) {
                int step = radius > inner && Math.abs(dx) < radius ? 2 * radius : 1;
                for (int dz = -radius; dz <= radius; dz += step) {
                    var chunk = HalahalaUrnBlockEntity.tickingChunk(level, center.x + dx, center.z + dz);
                    if (chunk == null) continue;
                    var pos = chunk.getPos().getMiddleBlockPosition(urn.getY());
                    float vis = AuraHelper.getVis(level, pos);
                    if (vis >= 0 && vis < MAX_VIS) pools.add(new Pool(pos, vis));
                }
            }
            // Fill the tightest pools first so their unused shares go to the rest of this ring.
            pools.sort(Comparator.comparingDouble(Pool::vis).reversed());
            boolean full = true;
            for (int i = 0; i < pools.size() && (whole > 0 || fraction > 0); i++) {
                Pool pool = pools.get(i);
                double remaining = whole + fraction;
                if (remaining - whole > fraction) remaining = Math.nextDown(remaining);
                float amount = pool.deposit(remaining, pools.size() - i);
                if (amount <= 0) {
                    full = false;
                    continue;
                }
                AuraHelper.addVis(level, pool.pos, amount);
                float after = AuraHelper.getVis(level, pool.pos);
                full &= after >= MAX_VIS;
                if (after <= pool.vis) continue;
                double accepted = (double) after - pool.vis;
                whole -= (long) accepted;
                fraction -= accepted - (long) accepted;
                if (fraction < 0) {
                    whole--;
                    fraction = Math.min(Math.nextDown(1.0), fraction + 1);
                }
                ATNetwork.syncAura(level, pool.pos);
                if (directions != 0xff) {
                    int dx = (pool.pos.getX() >> 4) - center.x;
                    int dz = (pool.pos.getZ() >> 4) - center.z;
                    if (dx != 0 || dz != 0) {
                        int sector = (int) Math.round(Math.atan2(dz, dx) * 4 / Math.PI);
                        directions |= 1 << (sector & 7);
                    }
                }
            }
            if (!full) break;
        }
        var remaining = new UrnFlux(whole, fraction);
        if (!stored.equals(remaining)) {
            PacketDistributor.sendToPlayersTrackingChunk(level, center,
                    UrnReleasePayload.fromStorage(urn, directions, stored));
        }
        return remaining;
    }
}
