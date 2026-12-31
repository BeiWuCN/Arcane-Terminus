package com.beiwu.arcaneterminus.item;

import com.leclowndu93150.thaumaturge.api.recipe.Blueprint;
import com.leclowndu93150.thaumaturge.content.recipe.dust.ItemMultiblockPlacer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public final class FormedDeviceItem extends ItemMultiblockPlacer {
    public FormedDeviceItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        var player = context.getPlayer();
        if (player == null || !player.isCreative()) return InteractionResult.FAIL;
        var level = context.getLevel();
        var pos = context.getClickedPos();
        if (!level.isAreaLoaded(pos.above(), 1)
                || !level.isInWorldBounds(pos.above(2))
                || level.registryAccess().registryOrThrow(Blueprint.REGISTRY_KEY).get(blueprint()) == null) {
            return InteractionResult.FAIL;
        }
        return super.place(context);
    }

    @Override
    protected ResourceKey<Blueprint> blueprint() {
        return ResourceKey.create(Blueprint.REGISTRY_KEY, BuiltInRegistries.BLOCK.getKey(getBlock()));
    }
}
