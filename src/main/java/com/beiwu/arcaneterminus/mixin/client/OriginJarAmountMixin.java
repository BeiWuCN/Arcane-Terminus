package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.block.OriginJarBlockEntity;
import com.leclowndu93150.thaumaturge.client.item.ThaumometerLensRenderer;
import com.leclowndu93150.thaumaturge.client.render.aspect.AspectTagWorldRenderer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({AspectTagWorldRenderer.class, ThaumometerLensRenderer.class})
public abstract class OriginJarAmountMixin {
    @Unique private static final String INFINITE_AMOUNT = Integer.toString(OriginJarBlockEntity.PER_ASPECT_AMOUNT);

    @ModifyExpressionValue(method = {
            "renderTagCloud(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/Minecraft;DDDLcom/leclowndu93150/thaumaturge/api/aspect/AspectList;Lnet/minecraft/core/Direction;FFLjava/util/function/Predicate;ZFFZ)V",
            "submitAmount"
    }, at = @At(value = "INVOKE",
            target = "Ljava/lang/Integer;toString(I)Ljava/lang/String;"))
    private static String arcaneTerminus$amount(String text) {
        if (!INFINITE_AMOUNT.equals(text)) return text;
        var mc = Minecraft.getInstance();
        return mc.level != null && mc.hitResult instanceof BlockHitResult hit
                && mc.level.getBlockEntity(hit.getBlockPos()) instanceof OriginJarBlockEntity ? "∞" : text;
    }
}
