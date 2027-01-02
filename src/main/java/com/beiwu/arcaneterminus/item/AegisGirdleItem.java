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
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.level.ExplosionKnockbackEvent;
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

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void protectLastCharge(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()
                || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        float damage = event.getNewDamage();
        float charge = player.getAbsorptionAmount();
        if (damage <= charge || !isEquipped(player)) return;
        var state = player.getData(TTAttachments.RUNIC_SHIELD);
        if (state.maxCharge <= 0) return;
        if (charge <= 0 && refillDepletedShield(player, state)) charge = player.getAbsorptionAmount();
        if (charge > 0 && damage > charge) event.setNewDamage(charge);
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

    @SubscribeEvent
    public static void preventKnockback(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isEquipped(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void preventExplosionKnockback(ExplosionKnockbackEvent event) {
        if (event.getAffectedEntity() instanceof ServerPlayer player && isEquipped(player)) {
            event.setKnockbackVelocity(Vec3.ZERO);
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
