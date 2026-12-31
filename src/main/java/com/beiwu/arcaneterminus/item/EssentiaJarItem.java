package com.beiwu.arcaneterminus.item;

import com.beiwu.arcaneterminus.block.EssentiaJarBlock;
import com.leclowndu93150.thaumaturge.api.aspect.AspectComponents;
import com.leclowndu93150.thaumaturge.api.aspect.Aspects;
import com.leclowndu93150.thaumaturge.content.essentia.item.ComponentEssentia;
import com.leclowndu93150.thaumaturge.content.essentia.jar.JarItem;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntityAlembic;
import com.leclowndu93150.thaumaturge.content.essentia.storage.SingleAspectItemStorage;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public final class EssentiaJarItem extends JarItem {
    public EssentiaJarItem(Block block, Properties properties) {
        super(block, properties);
    }

    public int capacity() {
        return ((EssentiaJarBlock) getBlock()).jarCapacity();
    }

    public static SingleAspectItemStorage storage(ItemStack stack) {
        return new SingleAspectItemStorage(stack, ComponentEssentia::jar, ((EssentiaJarItem) stack.getItem()).capacity(), false);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int amount = ComponentEssentia.jar(stack).getAspects().totalAmount();
        return amount <= 0 ? 0 : Math.clamp(Math.round(13.0 * amount / capacity()), 1, 13);
    }

    public static Component status(long amount, long capacity) {
        var format = NumberFormat.getIntegerInstance(Locale.ROOT);
        return Component.translatable("tooltip.arcane_terminus.jar_amount", format.format(amount), format.format(capacity));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        var contents = ComponentEssentia.jar(stack).getAspects();
        if (!contents.isEmpty()) lines.add(AspectComponents.name(contents.entries().getFirst().aspect()));
        lines.add(status(contents.totalAmount(), capacity()).copy().withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var player = context.getPlayer();
        var pos = context.getClickedPos();
        if (player == null || !(level.getBlockEntity(pos) instanceof BlockEntityAlembic alembic)
                || alembic.aspectKey() == null) return super.useOn(context);
        var aspect = Aspects.resolve(level, alembic.aspectKey());
        if (aspect == null) return super.useOn(context);
        var held = context.getItemInHand();
        var result = storage(held.copyWithCount(1)).insert(aspect, alembic.amount());
        int moved = result.amountMoved();
        if (moved == 0 || !alembic.releasesOn(Direction.UP)) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (alembic.extract(aspect, moved, Direction.UP, false) != moved) return InteractionResult.PASS;
        var filled = result.resultingStack();
        if (held.getCount() == 1) player.setItemInHand(context.getHand(), filled);
        else {
            held.shrink(1);
            if (!player.getInventory().add(filled)) player.drop(filled, false);
        }
        level.playSound(null, pos, TTSounds.JAR.get(), SoundSource.BLOCKS, 0.25F, 1);
        return InteractionResult.CONSUME;
    }
}
