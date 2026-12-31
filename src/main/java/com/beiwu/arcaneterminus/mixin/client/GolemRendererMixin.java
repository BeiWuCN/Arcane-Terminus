package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.client.model.GolemArmor;
import com.beiwu.arcaneterminus.registry.ATGolems;
import com.leclowndu93150.thaumaturge.api.golems.accessory.GolemAccessory;
import com.leclowndu93150.thaumaturge.client.golem.CopperGolemRig;
import com.leclowndu93150.thaumaturge.client.golem.GolemAccessoryRenderTable;
import com.leclowndu93150.thaumaturge.client.golem.GolemRenderState;
import com.leclowndu93150.thaumaturge.client.golem.GolemRenderer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GolemRenderer.class)
public abstract class GolemRendererMixin {
    @Unique
    private static final ResourceLocation arcaneTerminus$neutronEyes =
            ArcaneTerminus.identifier("textures/entity/golem/neutron_eyes.png");

    @Unique
    private static final ResourceLocation arcaneTerminus$blazeEyes =
            ArcaneTerminus.identifier("textures/entity/golem/blaze_cube_eyes.png");

    @WrapOperation(method = "renderParts", at = @At(value = "INVOKE",
            target = "Lcom/leclowndu93150/thaumaturge/client/golem/GolemSkins;forMaterial(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/resources/ResourceLocation;"))
    private static ResourceLocation arcaneTerminus$skin(ResourceLocation texture, Operation<ResourceLocation> original) {
        return GolemArmor.custom(texture) ? texture : original.call(texture);
    }

    @ModifyExpressionValue(method = "renderParts", at = @At(value = "FIELD",
            target = "Lcom/leclowndu93150/thaumaturge/client/golem/GolemSkins;EYES:Lnet/minecraft/resources/ResourceLocation;"))
    private static ResourceLocation arcaneTerminus$eyes(ResourceLocation eyes, @Local(argsOnly = true) GolemRenderState state) {
        if (state.props.material() == ATGolems.BLAZE_CUBE.get()) return arcaneTerminus$blazeEyes;
        return state.props.material() == ATGolems.NEUTRON.get() ? arcaneTerminus$neutronEyes : eyes;
    }

    @WrapWithCondition(method = "renderParts", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lcom/leclowndu93150/thaumaturge/client/golem/CopperGolemRig;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
    private static boolean arcaneTerminus$renderGlowingEyes(CopperGolemRig rig, PoseStack pose, VertexConsumer buffer,
            int light, int overlay, int color, @Local(argsOnly = true) GolemRenderState state) {
        if (state.props.material() == ATGolems.CRYSTAL_MATRIX.get()) return false;
        return state.props.material() != ATGolems.NEUTRON.get() || state.invisible
                || state.accessories.stream().anyMatch(a -> a.group() == GolemAccessory.Group.EYES);
    }

    @WrapMethod(method = "renderParts")
    private static void arcaneTerminus$plates(CopperGolemRig rig, GolemAccessoryRenderTable accessories,
            GolemRenderState state, PoseStack pose, MultiBufferSource buffers, boolean xray, int color, Operation<Void> original) {
        var body = rig.root().getChild("body");
        float scale = body.yScale;
        try {
            if (state.props.material() == ATGolems.NEUTRON.get()) body.yScale *= 1.125F;
            original.call(rig, accessories, state, pose, buffers, xray, color);
            if (!xray) GolemArmor.draw(rig, state, pose, buffers, color);
        } finally {
            body.yScale = scale;
        }
    }
}
