package com.beiwu.arcaneterminus.event;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.network.CollectorCostsPayload;
import com.beiwu.arcaneterminus.registry.ATWandParts;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import com.leclowndu93150.thaumaturge.content.wands.WandParts;
import committee.nova.mods.avaritia.common.entity.ImmortalItemEntity;
import committee.nova.mods.avaritia.init.registry.ModEntities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class ATServerEvents {
    private ATServerEvents() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, CollectorCostsPayload.current());
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide || !(event.getEntity() instanceof ItemEntity itemEntity)
                || itemEntity instanceof ImmortalItemEntity || !isSpecialWand(itemEntity.getItem())) return;

        ImmortalItemEntity immortal = ImmortalItemEntity.create(
                ModEntities.IMMORTAL.get(),
                level,
                itemEntity.getX(),
                itemEntity.getY(),
                itemEntity.getZ(),
                itemEntity.getItem());
        if (immortal == null) return;
        immortal.setDeltaMovement(itemEntity.getDeltaMovement());
        immortal.setPickUpDelay(0);
        if (level.addFreshEntity(immortal)) {
            event.setCanceled(true);
            itemEntity.discard();
        }
    }

    private static boolean isSpecialWand(ItemStack stack) {
        if (!(stack.getItem() instanceof ItemWand wand)) {
            return false;
        }
        WandParts parts = wand.getParts(stack);
        if (parts == null) {
            return false;
        }
        return parts.cap() == ATWandParts.CRYSTAL_MATRIX.get()
                || parts.cap() == ATWandParts.INFINITY.get()
                || parts.rod() == ATWandParts.NEUTRONIUM.get();
    }
}
