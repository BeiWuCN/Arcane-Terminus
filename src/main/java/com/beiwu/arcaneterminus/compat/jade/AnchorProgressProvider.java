package com.beiwu.arcaneterminus.compat.jade;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.NodeAnchorBlockEntity;
import com.leclowndu93150.thaumaturge.compat.jade.NodeComponentProvider;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.NonNull;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;


public enum AnchorProgressProvider implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation AURA_HINT = ArcaneTerminus.identifier("node_anchor/aura_hint");
    private static final String KEY = "jade.arcane_terminus.node_anchor.";

    @Override
    public @NonNull ResourceLocation getUid() {
        return JadeOption.NODE_ANCHOR.id;
    }

    @Override
    public void appendServerData(@NonNull CompoundTag tag, @NonNull BlockAccessor accessor) {
        var level = accessor.getLevel();
        var pos = accessor.getPosition();
        if (accessor.getBlockEntity() instanceof NodeAnchorBlockEntity) {
            if (level.hasNeighborSignal(pos)) {
                tag.putInt("anchor", -1);
                return;
            }
            pos = level.getBlockEntity(pos.above()) instanceof BlockEntityNode ? pos.above() : pos.below();
        }
        if (level.getBlockEntity(pos) instanceof BlockEntityNode node && NodeAnchorBlockEntity.protects(level, pos)) {
            tag.putInt("anchor", NodeAnchorBlockEntity.progress(node) * 100 / NodeAnchorBlockEntity.DURATION);
        }
    }

    static void filterNodeTooltip(ITooltip tooltip, BlockAccessor block) {
        if (!block.showDetails() || !block.getServerData().contains("anchor")
                || !(block.getBlockEntity() instanceof BlockEntityNode node) || !node.isEnergized()) return;

        String auraHint = Component.translatable("jade.thaumaturge.node.feeds_aura").getString();
        for (var element : tooltip.get(NodeComponentProvider.INSTANCE.getUid())) {
            if (auraHint.equals(element.getMessage())) {
                element.tag(AURA_HINT);
                tooltip.remove(AURA_HINT);
                return;
            }
        }
    }

    @Override
    public void appendTooltip(@NonNull ITooltip tooltip, @NonNull BlockAccessor accessor, @NonNull IPluginConfig config) {
        var data = accessor.getServerData();
        if (!data.contains("anchor")) return;
        int percent = data.getInt("anchor");
        tooltip.add(Component.translatable(KEY + (percent < 0 ? "off" : percent == 100 ? "done" : "progress"), percent));
    }
}
