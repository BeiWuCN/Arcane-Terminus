package com.beiwu.arcaneterminus.item;

import com.beiwu.arcaneterminus.entity.CausalityCollapserPearlEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

public class CausalityCollapserPearlItem extends Item {
    private static final float SHOOT_POWER = 2.25F;
    private static final float THROW_VOLUME = 0.5F;

    public CausalityCollapserPearlItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull InteractionResultHolder<ItemStack> use(Level level, Player player, @NonNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ENDER_PEARL_THROW,
                SoundSource.NEUTRAL,
                THROW_VOLUME,
                0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        if (level instanceof ServerLevel serverLevel) {
            var projectile = new CausalityCollapserPearlEntity(serverLevel, player, stack);
            var aim = player.getLookAngle();
            projectile.shoot(aim.x, aim.y, aim.z, SHOOT_POWER, 0.0F);
            serverLevel.addFreshEntity(projectile);
        }
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
