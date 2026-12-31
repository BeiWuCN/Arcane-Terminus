package com.beiwu.arcaneterminus.item;

import com.beiwu.arcaneterminus.registry.ATAspects;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPoolData;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPools;
import com.leclowndu93150.thaumaturge.network.ClientboundAspectGainPayload;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;

public class AkashicRecordsItem extends Item {
    private static final int POINTS_PER_ASPECT = 999;

    public AkashicRecordsItem(Properties properties) {
        super(properties);
    }

    private static void grantAspectPoints(ServerPlayer player) {
        var registry = player.level().registryAccess().lookup(IAspect.REGISTRY_KEY).orElse(null);
        if (registry == null) {
            return;
        }
        AspectPoolData data = AspectPools.data(player);
        var gains = new ArrayList<ClientboundAspectGainPayload>();
        for (Holder.Reference<IAspect> holder : registry.listElements().toList()) {
            ResourceLocation id = holder.key().location();
            if (holder.is(ATAspects.SPATIOTEMPUS) || holder.is(ATAspects.COSMOS)
                    || holder.is(ATAspects.INFINITAS) || holder.is(ATAspects.TERMINUS)) {
                continue;
            }
            int previous = data.amount(id);
            data.add(id, POINTS_PER_ASPECT);
            data.discover(id);
            int gained = data.amount(id) - previous;
            if (gained > 0) {
                gains.add(new ClientboundAspectGainPayload(id, gained));
            }
        }
        AspectPools.sync(player);
        for (var gain : gains) {
            PacketDistributor.sendToPlayer(player, gain);
        }
        if (!gains.isEmpty()) {
            player.playNotifySound(TTSounds.LEARN.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
        }
    }

    @Override
    public @NonNull InteractionResultHolder<ItemStack> use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        }
        grantAspectPoints(serverPlayer);
        player.getItemInHand(hand).shrink(1);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
