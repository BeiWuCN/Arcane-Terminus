package com.beiwu.arcaneterminus.mixin;

import com.beiwu.arcaneterminus.block.NodeAnchorBlockEntity;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityNode.class)
abstract class AnchoredNodeMixin {
    @Unique
    private boolean arcaneTerminus$anchored() {
        var node = (BlockEntityNode) (Object) this;
        return node.getLevel() instanceof ServerLevel level && NodeAnchorBlockEntity.protects(level, node.getBlockPos());
    }

    @Inject(method = {"allowDischarge", "erodePureNode", "drain", "drainToWand"}, at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$protectContents(CallbackInfoReturnable<Boolean> cir) {
        if (arcaneTerminus$anchored()) cir.setReturnValue(false);
    }

    @Inject(method = "handleDecay", at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$preventDecay(ServerLevel level, net.minecraft.core.BlockPos pos, boolean changed,
                                             CallbackInfoReturnable<Boolean> cir) {
        if (arcaneTerminus$anchored()) cir.setReturnValue(changed);
    }

    @Inject(method = {"starve", "driftFromChunkHealth", "removeDepleted", "collapse"}, at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$preserveNode(CallbackInfo ci) {
        if (arcaneTerminus$anchored()) ci.cancel();
    }
}
