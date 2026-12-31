package com.beiwu.arcaneterminus.capabilities;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.api.aspect.AspectCapabilities;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.IAspectSource;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntityAlembic;
import net.minecraft.core.Holder;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID)
public record AlembicSource(BlockEntityAlembic alembic) implements IAspectSource {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlock(AspectCapabilities.CONTAINER, (level, pos, state, entity, side) ->
                side == null && entity instanceof BlockEntityAlembic alembic ? new AlembicSource(alembic) : null,
                ATBlocks.NEUTRONIUM_ALEMBIC.get());
    }

    @Override public boolean isBlocked() { return alembic.isRemoved(); }
    @Override public AspectList getAspects() { return alembic.getAspects(); }
    @Override public void setAspects(AspectList aspects) { alembic.setAspects(aspects); }
    @Override public int amountOf(Holder<IAspect> aspect) { return alembic.amountOf(aspect); }
    @Override public boolean accepts(Holder<IAspect> aspect) { return alembic.accepts(aspect); }
    @Override public int fill(Holder<IAspect> aspect, int amount) { return alembic.fill(aspect, amount); }
    @Override public boolean drain(Holder<IAspect> aspect, int amount) {
        return !isBlocked() && amount > 0 && alembic.drain(aspect, amount);
    }
}
