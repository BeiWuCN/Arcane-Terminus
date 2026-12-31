package com.beiwu.arcaneterminus.item;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.network.AegisRefillPayload;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.content.equipment.runic.RunicShieldState;
import com.leclowndu93150.thaumaturge.registry.TTAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class AegisGirdleItem extends Item {
    public static final int SHIELD_BONUS = 500;

    public AegisGirdleItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(ServerPlayer player) {
        return !equippedStack(player).isEmpty();
    }

    public static ItemStack equippedStack(Player player) {
        return ModList.get().isLoaded("curios") ? CuriosAccess.find(player) : ItemStack.EMPTY;
    }

    public static boolean refillDepletedShield(ServerPlayer player, RunicShieldState state) {
        if (state.maxCharge > 0 && player.isAlive() && player.getAbsorptionAmount() <= 0.0F && isEquipped(player)) {
            player.setAbsorptionAmount(state.maxCharge);
            state.lastCharge = state.maxCharge;
            return player.getAbsorptionAmount() >= state.maxCharge;
        }
        return false;
    }

    @SubscribeEvent
    public static void refillAfterDamage(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getReduction(DamageContainer.Reduction.ABSORPTION) > 0.0F
                && refillDepletedShield(player, player.getData(TTAttachments.RUNIC_SHIELD))) {
            PacketDistributor.sendToPlayer(player, new AegisRefillPayload(
                    player.level().dimension().location(), player.level().getGameTime()));
        }
    }

    private static final class CuriosAccess {
        private static ItemStack find(Player player) {
            return CuriosApi.getCuriosInventory(player)
                    .flatMap(inventory -> inventory.findFirstCurio(stack -> stack.is(ATItems.AEGIS_GIRDLE)))
                    .map(result -> result.stack())
                    .orElse(ItemStack.EMPTY);
        }
    }
}
