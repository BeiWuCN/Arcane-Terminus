package com.beiwu.arcaneterminus.item;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.HalahalaUrnBlockEntity;
import com.beiwu.arcaneterminus.registry.ATCriteria;
import com.beiwu.arcaneterminus.registry.ATItems;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerFx;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FastColor;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public final class PulvisPhilosophorumItem extends Item {
    private static final ThreadLocal<Boolean> PRISMATIC_PARTICLES = new ThreadLocal<>();

    public PulvisPhilosophorumItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        // The recipe sees the real catalyst item. Thaumaturge consumes only the isolated copy.
        boolean nested = hasPrismaticParticles();
        PRISMATIC_PARTICLES.set(true);
        try {
            if (context.getLevel().getBlockEntity(context.getClickedPos()) instanceof HalahalaUrnBlockEntity urn) {
                return sprinkleUrn(context, urn);
            }
            return TTItems.SALIS_MUNDUS.get().useOn(new DustUseContext(context));
        } finally {
            if (!nested) {
                PRISMATIC_PARTICLES.remove();
            }
        }
    }

    private InteractionResult sprinkleUrn(UseOnContext context, HalahalaUrnBlockEntity urn) {
        var player = context.getPlayer();
        var level = context.getLevel();
        var pos = context.getClickedPos();
        if (player == null || player.isSpectator() || !player.mayBuild() || !level.mayInteract(player, pos)
                || !player.getItemInHand(context.getHand()).is(this)
                || !player.mayUseItemAt(pos, context.getClickedFace(), context.getItemInHand())
                || !urn.catalyst().isEmpty()) return InteractionResult.FAIL;
        if (level instanceof ServerLevel server && player instanceof ServerPlayer user) {
            if (!urn.releaseVis(server)) return InteractionResult.FAIL;
            ATCriteria.RESTORE_AURA.get().trigger(user);
            DustTriggerFx.emitUseBurst(server, user, context.getHand(), pos);
            server.playSound(null, pos, TTSounds.DUST.get(), SoundSource.PLAYERS, 0.33F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    public static boolean hasPrismaticParticles() {
        return Boolean.TRUE.equals(PRISMATIC_PARTICLES.get());
    }

    public static int prismaticParticleColor(float shade) {
        if (shade < 0.50F) {
            return FastColor.ARGB32.lerp(shade / 0.50F, 0xFFE980BB, 0xFFC3A1EE);
        }
        if (shade < 0.90F) {
            return FastColor.ARGB32.lerp((shade - 0.50F) / 0.40F, 0xFFC3A1EE, 0xFFA5C9F6);
        }
        return FastColor.ARGB32.lerp((shade - 0.90F) / 0.10F, 0xFFA5C9F6, 0xFFFFEEF9);
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return true;
    }

    @SubscribeEvent
    public static void allowUseOnInteractiveBlocks(UseItemOnBlockEvent event) {
        if (event.getUsePhase() == UseItemOnBlockEvent.UsePhase.BLOCK
                && event.getItemStack().is(ATItems.PULVIS_PHILOSOPHORUM)
                && event.getPlayer() != null && event.getPlayer().isCrouching()) {
            event.cancelWithResult(ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION);
        }
    }

    private static final class DustUseContext extends UseOnContext {
        private DustUseContext(UseOnContext original) {
            super(original.getLevel(), original.getPlayer(), original.getHand(),
                    original.getItemInHand().copyWithCount(1),
                    new BlockHitResult(original.getClickLocation(), original.getClickedFace(),
                            original.getClickedPos(), original.isInside()));
        }
    }
}
