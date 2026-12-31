package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.client.render.MatrixHalo;
import com.beiwu.arcaneterminus.client.render.WorldGlowPass;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.client.model.entity.MatrixCubeModel;
import com.leclowndu93150.thaumaturge.client.render.blockentity.InfusionMatrixRenderer;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InfusionMatrixRenderer.class)
public abstract class LimitMatrixRendererMixin {
    @Shadow @Final private MatrixCubeModel model;
    @Unique private boolean arcaneTerminus$limit;
    @Unique private boolean arcaneTerminus$worldMatrix;
    @Unique private int arcaneTerminus$frame;

    @Inject(method = "render(Lcom/leclowndu93150/thaumaturge/content/infusion/BlockEntityInfusionMatrix;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("HEAD"))
    private void arcaneTerminus$selectMatrix(BlockEntityInfusionMatrix matrix, float partial, PoseStack pose,
                                             MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
        arcaneTerminus$limit = matrix.getBlockState().is(ATBlocks.LIMIT_MATRIX.get());
        var level = matrix.getLevel();
        arcaneTerminus$worldMatrix = arcaneTerminus$limit && level != null
                && level.getBlockEntity(matrix.getBlockPos()) == matrix;
        if (level == null && arcaneTerminus$limit) level = Minecraft.getInstance().level;
        long time = level == null ? net.minecraft.Util.getMillis() / 50L : level.getGameTime();
        arcaneTerminus$frame = (int) (time / 2 % 32);
    }

    @ModifyExpressionValue(method = "render(Lcom/leclowndu93150/thaumaturge/content/infusion/BlockEntityInfusionMatrix;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE", target = "Lcom/leclowndu93150/thaumaturge/content/infusion/BlockEntityInfusionMatrix;isCrafting()Z"))
    private boolean arcaneTerminus$showAfterglow(boolean crafting, BlockEntityInfusionMatrix matrix) {
        return crafting || arcaneTerminus$worldMatrix && WorldGlowPass.isAvailable(true)
                && ((MatrixHalo.Source) (Object) matrix).arcaneTerminus$halo().visible();
    }

    @ModifyExpressionValue(method = "render(Lcom/leclowndu93150/thaumaturge/content/infusion/BlockEntityInfusionMatrix;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE", target = "Lcom/leclowndu93150/thaumaturge/client/render/blockentity/InfusionMatrixRenderer;oscillate(FI)F"))
    private float arcaneTerminus$reduceBob(float oscillation, BlockEntityInfusionMatrix matrix, float partial,
                                            PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!arcaneTerminus$worldMatrix) return oscillation;
        float phase = (matrix.getLevel().getGameTime() % 100 + partial) / 100.0F;
        float desiredBob = 0.085F * Mth.sin(phase * Mth.TWO_PI);
        float craftBlend = Math.min(matrix.clientCraftTicks, 15) / 15.0F;
        return craftBlend <= 0.0F ? oscillation : desiredBob * 3.5F / craftBlend;
    }

    @WrapOperation(method = "render(Lcom/leclowndu93150/thaumaturge/content/infusion/BlockEntityInfusionMatrix;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE", target = "Lcom/leclowndu93150/thaumaturge/client/render/blockentity/InfusionMatrixRenderer;drawHalo(IZFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V"))
    private void arcaneTerminus$prismaticHalo(InfusionMatrixRenderer renderer, int ticks, boolean fancy,
                                              float startup, float y, PoseStack pose, MultiBufferSource buffers,
                                              Operation<Void> original, BlockEntityInfusionMatrix matrix, float partial) {
        if (arcaneTerminus$worldMatrix && WorldGlowPass.isAvailable(true)) {
            if (!matrix.isCrafting()) {
                ((MatrixHalo.Source) (Object) matrix).arcaneTerminus$halo()
                        .fade(pose, matrix.getBlockPos().asLong(), partial, startup, y);
                return;
            }
            long start = ((MatrixCraftTimeAccessor) (Object) matrix).arcaneTerminus$craftStartedAt();
            MatrixHalo.render(pose, matrix.getBlockPos().asLong() ^ start, ticks + partial, startup, y, ticks + partial);
        } else {
            original.call(renderer, ticks, fancy, startup, y, pose, buffers);
        }
    }

    @WrapOperation(method = "render(Lcom/leclowndu93150/thaumaturge/content/infusion/BlockEntityInfusionMatrix;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE", target = "Lcom/leclowndu93150/thaumaturge/client/render/blockentity/InfusionMatrixRenderer;renderCube(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/RenderType;Lnet/minecraft/client/renderer/RenderType;IFFFI)V"))
    private void arcaneTerminus$renderCube(InfusionMatrixRenderer renderer, PoseStack pose, MultiBufferSource buffers,
                                           RenderType base, RenderType glow, int light, float time, float startUp,
                                           float craftBlend, int cubeIndex, Operation<Void> original) {
        if (!arcaneTerminus$limit) {
            original.call(renderer, pose, buffers, base, glow, light, time, startUp, craftBlend, cubeIndex);
            return;
        }
        var texture = arcaneTerminus$texture(cubeIndex, false);
        if (arcaneTerminus$worldMatrix && !IrisCompat.isShadowPass() && WorldGlowPass.isAvailable(true)) {
            // A shader pack can jitter the entity depth. Draw shell and runes together on one surface.
            Matrix4f transform = new Matrix4f(pose.last().pose());
            WorldGlowPass.enqueue(texture, true, (buffer, camera) -> {
                PoseStack matrixPose = new PoseStack();
                matrixPose.last().pose().set(transform);
                model.glow.render(matrixPose, buffer, light, 0, -1);
            });
            return;
        }
        original.call(renderer, pose, buffers, RenderType.entityCutout(texture),
                RenderType.entityTranslucentEmissive(arcaneTerminus$texture(cubeIndex, true), false),
                light, time, 1.0F, craftBlend, cubeIndex);
    }

    @WrapOperation(method = "renderCube", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
    private void arcaneTerminus$separateGlowSurface(ModelPart part, PoseStack pose, VertexConsumer vertices,
                                                    int light, int overlay, int color, Operation<Void> original) {
        if (!arcaneTerminus$limit) {
            original.call(part, pose, vertices, light, overlay, color);
            return;
        }
        if (arcaneTerminus$worldMatrix && IrisCompat.isShadowPass()) return;
        pose.pushPose();
        try {
            // The upstream glow cube and its opaque base use identical geometry.
            pose.scale(1.004F, 1.004F, 1.004F);
            original.call(part, pose, vertices, light, overlay, -1);
        } finally {
            pose.popPose();
        }
    }

    @Unique
    private ResourceLocation arcaneTerminus$texture(int cubeIndex, boolean glow) {
        String name = cubeIndex == 0 ? "core" : "outer";
        return ArcaneTerminus.identifier("textures/block/limit_matrix/" + name
                + (glow ? "_glow_" : "_") + arcaneTerminus$frame + ".png");
    }

    @ModifyConstant(method = "renderCube", constant = @Constant(intValue = 12930303))
    private int arcaneTerminus$neutralGlow(int original) {
        return arcaneTerminus$limit ? 0xFFFFFF : original;
    }
}
