package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.api.interfaces.IFluxRiftCollapsible;
import com.leclowndu93150.thaumaturge.content.entity.EntityFluxRift;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntityFluxRift.class)
public abstract class EntityFluxRiftMixin implements IFluxRiftCollapsible {
    @Unique
    private int arcaneTerminus$collapseSpeed = 1;

    @Shadow
    public abstract void beginCollapse();

    @Shadow
    public abstract int currentSize();

    @Shadow
    public abstract boolean isCollapsing();

    @Override
    public void arcane_terminus$collapse(int durationTicks) {
        var rift = (EntityFluxRift) (Object) this;
        if (isCollapsing()) return;
        rift.getPersistentData().putBoolean("arcane_terminus:paradox_collapse", true);
        beginCollapse();
        int maxSize = currentSize();
        if (durationTicks > 0) {
            arcaneTerminus$collapseSpeed = Math.max(1, (int) Math.ceil((double) maxSize / durationTicks));
        }
    }

    @ModifyVariable(method = "resize(I)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int arcaneTerminus$accelerateCollapse(int size) {
        if (arcaneTerminus$collapseSpeed > 1
                && isCollapsing()
                && size == currentSize() - 1) {
            return Math.max(1, size - (arcaneTerminus$collapseSpeed - 1));
        }
        return size;
    }
}
