package com.beiwu.arcaneterminus.mixin;

import com.leclowndu93150.thaumaturge.content.infusion.EssentiaSources;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(EssentiaSources.class)
public interface EssentiaSourcesAccessor {
    @Invoker("scan")
    List<BlockPos> arcaneTerminus$scan(ServerLevel level);
}
