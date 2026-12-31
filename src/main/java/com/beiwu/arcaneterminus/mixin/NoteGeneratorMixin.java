package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.research.ResearchPuzzle;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.content.research.note.NoteGenerator;
import com.leclowndu93150.thaumaturge.content.research.note.ResearchNoteData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoteGenerator.class)
public abstract class NoteGeneratorMixin {
    @Inject(method = "generate", at = @At("RETURN"), cancellable = true)
    private static void arcaneTerminus$protectSolution(ResourceLocation entry, int index, AspectList anchors,
            int complexity, RandomSource random, CallbackInfoReturnable<ResearchNoteData> cir) {
        if (!ArcaneTerminus.MODID.equals(entry.getNamespace())) return;
        var note = cir.getReturnValue();
        cir.setReturnValue(new ResearchPuzzle(note).generate(note, random));
    }
}
