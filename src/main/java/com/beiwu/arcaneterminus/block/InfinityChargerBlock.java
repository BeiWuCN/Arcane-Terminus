package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.event.SpellInscribeEvent;
import com.leclowndu93150.thaumaturge.content.aura.AuraManager;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockNode;
import com.leclowndu93150.thaumaturge.content.workbench.BlockArcaneWorkbenchCharger;
import com.leclowndu93150.thaumaturge.content.workbench.InventoryArcaneWorkbench;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import com.leclowndu93150.thaumaturge.content.workbench.BlockEntityArcaneWorkbench;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.transaction.Transaction;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public class InfinityChargerBlock extends BlockArcaneWorkbenchCharger {
    private static final Map<ServerLevel, Sample> SAMPLES = new WeakHashMap<>();

    private record Sample(long tick, int radius, Map<ChunkPos, Integer> totals) {}

    public static int playerLimit(BlockEntityArcaneWorkbench bench, ServerPlayer player) {
        var level = player.serverLevel();
        if (bench.getLevel() != level || !(level.getBlockState(bench.getBlockPos().above()).getBlock() instanceof InfinityChargerBlock)) return -1;
        return availableVis(level, player.chunkPosition(), level.getServer().getPlayerList().getSimulationDistance());
    }

    public static int availableVis(ServerLevel level, BlockPos station) {
        int radius = level.getServer().getPlayerList().getSimulationDistance();
        var player = level.getNearestPlayer(station.getX() + 0.5, station.getY() + 0.5, station.getZ() + 0.5,
                (radius + 1) * 16.0, false);
        return player == null ? 0 : availableVis(level, player.chunkPosition(), radius);
    }

    public static int availableVis(ServerLevel level, ChunkPos center, int radius) {
        var sample = SAMPLES.get(level);
        if (sample == null || sample.tick != level.getGameTime() || sample.radius != radius) {
            sample = new Sample(level.getGameTime(), radius, new HashMap<>());
            SAMPLES.put(level, sample);
        }
        return sample.totals.computeIfAbsent(center, origin -> {
            double total = 0;
            for (int x = origin.x - radius; x <= origin.x + radius; x++) {
                for (int z = origin.z - radius; z <= origin.z + radius; z++) {
                    var aura = AuraManager.chunkAt(level, new ChunkPos(x, z));
                    if (aura == null) continue;
                    float vis = aura.getVis();
                    if (Float.isFinite(vis) && vis > 0) total += vis;
                }
            }
            return (int) Math.floor(total * Math.E);
        });
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        if (!level.isClientSide && !old.is(this)) level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, 10);
        if (!(level.getBlockEntity(pos.below()) instanceof BlockEntityArcaneWorkbench bench)) return;
        var stack = bench.getInventory().wandStack();
        if (stack.isEmpty()) return;
        int max = WandVisHelper.getMaxVis(stack);
        if (TTAspects.PRIMALS.stream().noneMatch(key -> WandVisHelper.getVis(stack, key) < max)) return;
        var center = new ChunkPos(pos);
        var registry = level.registryAccess().lookupOrThrow(IAspect.REGISTRY_KEY);
        boolean changed = false;
        var charged = stack.copy();
        try (var transaction = Transaction.openRoot()) {
            for (int x = center.x - 8; x <= center.x + 8; x++) {
                for (int z = center.z - 8; z <= center.z + 8; z++) {
                    var chunk = level.getChunkSource().getChunkNow(x, z);
                    if (chunk == null) continue;
                    for (var entity : chunk.getBlockEntities().values()) {
                        if (!(entity instanceof BlockEntityNode node) || node.isRemoved() || !node.isEnergized()) continue;
                        for (var key : TTAspects.PRIMALS) {
                            int room = max - WandVisHelper.getVis(charged, key);
                            if (room <= 0) continue;
                            var aspect = registry.getOrThrow(key);
                            int request = Math.min(room, node.availableCentivis(aspect));
                            if (request <= 0) continue;
                            int amount = node.drainCentivis(aspect, request, transaction);
                            if (amount <= 0) continue;
                            if (WandVisHelper.addRealVis(charged, key, amount, true) != 0) return;
                            changed = true;
                        }
                    }
                }
            }
            if (!changed || bench.getInventory().wandStack() != stack) return;
            transaction.commit();
        }
        // An open workbench previews its recipe in a new transaction on inventory change.
        bench.getInventory().setItem(InventoryArcaneWorkbench.WAND_SLOT, charged);
    }

    @SubscribeEvent
    public static void beforeInscription(SpellInscribeEvent event) {
        if (!(event.player().level() instanceof ServerLevel level)
                || !(level.getBlockState(event.pos().above()).getBlock() instanceof InfinityChargerBlock)) return;
        var tier = Spells.tierOf(event.focus());
        if (tier.isEmpty()) return;
        double required = event.summary().complexity() * 10.0 + tier.get().complexity() / 5.0;
        if (required > availableVis(level, event.player().chunkPosition(), level.getServer().getPlayerList().getSimulationDistance())) {
            event.setCanceled(true);
            event.player().displayClientMessage(net.minecraft.network.chat.Component.translatable("message.arcane_terminus.charger_short"), true);
        }
    }

    public InfinityChargerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean canSurvive(@NonNull BlockState state, @NonNull LevelReader level, @NonNull BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return super.canSurvive(state, level, pos)
                || below.getBlock() instanceof NodeAnchorBlock
                || below.getBlock() instanceof BlockNode;
    }
}
