package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.item.SibylLeafItem;
import com.beiwu.arcaneterminus.registry.ATAspects;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.content.research.note.ResearchNoteData;
import com.leclowndu93150.thaumaturge.content.research.table.BlockEntityResearchTable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityResearchTable.class)
public abstract class BlockEntityResearchTableMixin {
    @Shadow
    private void writeNoteData(ResearchNoteData note) {
        throw new AssertionError();
    }

    @Inject(method = "ensureNotePuzzle", at = @At("HEAD"))
    private void arcaneTerminus$updateDustNoteAnchors(CallbackInfo ci) {
        var table = (BlockEntityResearchTable) (Object) this;
        if (!(table.getLevel() instanceof ServerLevel level)) {
            return;
        }
        var note = table.noteData();
        if (note == null || note.complete() || !note.entry().equals(ArcaneTerminus.identifier("pulvis_philosophorum"))) {
            return;
        }

        var aspects = level.registryAccess().lookupOrThrow(IAspect.REGISTRY_KEY);
        var updated = note;
        for (var cell : note.cells()) {
            if (cell.type() != ResearchNoteData.TYPE_ROOT || cell.aspect().isEmpty()) {
                continue;
            }
            var aspect = cell.aspect().orElseThrow();
            if (aspect.is(TTAspects.COGNITIO)) {
                updated = updated.withCell(cell.hex(), cell.type(), aspects.getOrThrow(TTAspects.PERMUTATIO));
            } else if (aspect.is(TTAspects.POTENTIA)) {
                updated = updated.withCell(cell.hex(), cell.type(), aspects.getOrThrow(ATAspects.INFINITAS));
            }
        }
        if (updated != note) {
            writeNoteData(updated);
        }
    }

    @Inject(method = "hasPlayerItem", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$hasLeafPaper(Player player, Item item, CallbackInfoReturnable<Boolean> cir) {
        if (SibylLeafItem.substitutesFor(player, item)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "consumePlayerItem", at = @At("HEAD"), cancellable = true)
    private static void arcaneTerminus$keepLeafPaper(Player player, Item item, CallbackInfo ci) {
        if (SibylLeafItem.substitutesFor(player, item)) {
            ci.cancel();
        }
    }
}
