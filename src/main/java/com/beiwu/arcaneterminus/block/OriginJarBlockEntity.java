package com.beiwu.arcaneterminus.block;

import com.beiwu.arcaneterminus.registry.ATBlockEntities;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaCapabilities;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaPull;
import com.leclowndu93150.thaumaturge.api.essentia.IEssentiaStorage;
import com.leclowndu93150.thaumaturge.api.transaction.TransactionContext;
import com.leclowndu93150.thaumaturge.content.essentia.jar.AbstractBlockEntityJar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class OriginJarBlockEntity extends AbstractBlockEntityJar implements IEssentiaStorage {
    public static final int PER_ASPECT_AMOUNT = 32767;

    private @Nullable Registry<IAspect> cachedRegistry;
    private AspectList contents = AspectList.EMPTY;

    public OriginJarBlockEntity(BlockPos pos, BlockState state) {
        super(ATBlockEntities.ORIGIN_JAR.get(), pos, state);
    }

    @Override
    public @Nullable IEssentiaStorage storage(Direction side) {
        return releasesOn(side) ? this : null;
    }

    @Override
    public AspectList contents() {
        return getAspects();
    }

    @Override
    public long contentRevision() {
        return 0;
    }

    @Override
    public int insert(Holder<IAspect> aspect, int amount, boolean simulate) {
        return 0;
    }

    @Override
    public int extract(Holder<IAspect> aspect, int amount, boolean simulate) {
        return holds(aspect, amount) ? amount : 0;
    }

    @Override
    public int extract(Holder<IAspect> aspect, int amount, TransactionContext transaction) {
        return holds(aspect, amount) ? amount : 0;
    }

    @Override
    public AspectList getAspects() {
        if (level == null) return AspectList.EMPTY;
        var registry = level.registryAccess().registryOrThrow(IAspect.REGISTRY_KEY);
        // Older saves contain a partial Contents list. The current registry defines the entire supply.
        if (cachedRegistry != registry) {
            contents = AspectList.ofEntries(registry.holders()
                    .map(holder -> new AspectInstance(holder, PER_ASPECT_AMOUNT)).toList());
            cachedRegistry = registry;
        }
        return contents;
    }

    @Override
    public int amountOf(Holder<IAspect> aspect) {
        return getAspects().amountOf(aspect);
    }

    @Override
    public boolean holds(Holder<IAspect> aspect, int amount) {
        return amount > 0 && aspect != null && amountOf(aspect) > 0;
    }

    @Override
    public boolean drain(Holder<IAspect> aspect, int amount) {
        return holds(aspect, amount);
    }

    public @Nullable Holder<IAspect> requestedAspect() {
        if (level == null) return null;
        var neighbor = level.getCapability(EssentiaCapabilities.CONDUIT, worldPosition.above(), Direction.DOWN);
        return neighbor == null ? null : neighbor.pull(Direction.DOWN).aspect();
    }

    @Override
    public @Nullable Holder<IAspect> heldAspect(@Nullable Direction face) {
        if (!releasesOn(face)) return null;
        var requested = requestedAspect();
        if (requested != null) return amountOf(requested) > 0 ? requested : null;
        var entries = getAspects().entries();
        return entries.isEmpty() ? null : entries.getFirst().aspect();
    }

    @Override
    public int heldAmount(@Nullable Direction face) {
        return heldAspect(face) == null ? 0 : PER_ASPECT_AMOUNT;
    }

    @Override
    public int extract(Holder<IAspect> aspect, int amount, Direction face, boolean simulate) {
        return releasesOn(face) ? extract(aspect, amount, simulate) : 0;
    }

    @Override
    public int insert(Holder<IAspect> aspect, int amount, Direction face, boolean simulate) {
        return 0;
    }

    @Override
    public int roomFor(Holder<IAspect> aspect, Direction face) {
        return 0;
    }

    @Override
    public EssentiaPull pull(@Nullable Direction face) {
        return EssentiaPull.NONE;
    }

    @Override
    public int pullThreshold() {
        return 0;
    }

    @Override
    public boolean receivesOn(Direction face) {
        return false;
    }

    @Override
    public void setAspects(AspectList aspects) {}

    @Override
    public boolean accepts(Holder<IAspect> aspect) {
        return false;
    }

    @Override
    public int fill(Holder<IAspect> aspect, int amount) {
        return Math.max(0, amount);
    }

    @Override
    public boolean isBlocked() {
        return false;
    }
}
