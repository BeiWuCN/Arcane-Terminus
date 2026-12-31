package com.beiwu.arcaneterminus.item;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.registry.ATDataComponents;
import com.beiwu.arcaneterminus.registry.ATGolems.Work;
import com.leclowndu93150.thaumaturge.api.golems.ISealDisplayer;
import com.leclowndu93150.thaumaturge.api.golems.seals.SealPos;
import com.leclowndu93150.thaumaturge.content.golem.seals.SealHandler;
import com.leclowndu93150.thaumaturge.registry.TTSeals;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

public final class OmnisealItem extends Item implements ISealDisplayer {
    private static final Work[] JOBS = Work.values();

    public OmnisealItem(Properties properties) {
        super(properties);
    }

    private static Work job(ItemStack stack) {
        String id = stack.get(ATDataComponents.SEAL_JOB.get());
        for (Work job : JOBS) if (job.id().equals(id)) return job;
        return Work.PICKUP;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            int step = player.isShiftKeyDown() ? -1 : 1;
            Work next = JOBS[Math.floorMod(job(stack).ordinal() + step, JOBS.length)];
            if (next == Work.PICKUP) stack.remove(ATDataComponents.SEAL_JOB.get());
            else stack.set(ATDataComponents.SEAL_JOB.get(), next.id());
            player.displayClientMessage(Component.translatable(next.label()), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        if (player == null || player.isShiftKeyDown()) return InteractionResult.PASS;
        var pos = context.getClickedPos();
        var side = context.getClickedFace();
        var level = context.getLevel();
        var id = ArcaneTerminus.identifier(job(stack).id());
        var type = TTSeals.registry().get(id);
        if (type == null || !player.mayUseItemAt(pos, side, stack)
                || !type.placement().allows(level, pos, side)) return InteractionResult.FAIL;
        if (level instanceof ServerLevel server) {
            if (!SealHandler.place(server, new SealPos(pos, side), id, type, player)) return InteractionResult.FAIL;
            if (!player.hasInfiniteMaterials()) stack.shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(job(stack).label()));
    }
}
