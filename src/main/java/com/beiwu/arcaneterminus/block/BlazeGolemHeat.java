package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.beiwu.arcaneterminus.registry.ATGolems;
import com.leclowndu93150.thaumaturge.api.golems.IGolemAPI;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntitySmelter;
import com.leclowndu93150.thaumaturge.content.infernalfurnace.BlockEntityInfernalFurnace;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class BlazeGolemHeat {
    private static final int DURATION = 60 * 20;
    private static final int SPEED = 20;

    private BlazeGolemHeat() {}

    public static void deliver(ServerLevel level, BlockPos pos, IGolemAPI golem) {
        if (golem.properties().material() != ATGolems.BLAZE_CUBE.get() || !level.isLoaded(pos)) return;
        var furnace = level.getBlockEntity(pos);
        if (furnace instanceof AbstractFurnaceBlockEntity
                || furnace instanceof BlockEntitySmelter && !(furnace instanceof CosmicNeutroniumEssentiaSmelteryBlockEntity)
                || furnace instanceof BlockEntityInfernalFurnace && !(furnace.getBlockState().getBlock() instanceof NineRealmsFurnaceBlock)) {
            furnace.setData(ATBlockEntities.GOLEM_HEAT_UNTIL, level.getGameTime() + DURATION);
        }
    }

    public static int bonus(BlockEntity furnace, int remaining) {
        Long until = furnace.getExistingDataOrNull(ATBlockEntities.GOLEM_HEAT_UNTIL);
        if (until == null || !(furnace.getLevel() instanceof ServerLevel level)) return 0;
        if (level.getGameTime() >= until) {
            furnace.removeData(ATBlockEntities.GOLEM_HEAT_UNTIL);
            return 0;
        }
        // The furnace itself advances the last tick and settles the recipe.
        return remaining > 1 ? Math.min(SPEED - 1, remaining - 1) : 0;
    }
}
