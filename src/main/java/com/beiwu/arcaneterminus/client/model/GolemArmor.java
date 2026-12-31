package com.beiwu.arcaneterminus.client.model;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.registry.ATGolems;
import com.leclowndu93150.thaumaturge.api.golems.accessory.GolemAccessory;
import com.leclowndu93150.thaumaturge.client.golem.CopperGolemRig;
import com.leclowndu93150.thaumaturge.client.golem.GolemRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class GolemArmor {
    private static final ModelPart BLAZE_ARMOR = bakeBlazeArmor();

    private GolemArmor() {}

    private static ModelPart bakeBlazeArmor() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(24, 48).addBox(-3, -5, -3.85F, 6, 4, 1)
                .texOffs(0, 54).addBox(-3, -6, 2.7F, 6, 5, 2), PartPose.ZERO);
        root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(42, 30).addBox(-2.5F, -1.5F, -3, 5, 3, 6)
                .texOffs(42, 40).addBox(-2.5F, 4, -3, 5, 4, 6), PartPose.ZERO);
        root.addOrReplaceChild("boot", CubeListBuilder.create()
                .texOffs(18, 54).addBox(-2, 3, -2.85F, 4, 2, 5, new CubeDeformation(-0.04F, 0, 0.04F)), PartPose.ZERO);
        var helm = CubeListBuilder.create().texOffs(0, 36).addBox(-5, -5.85F, -5.55F, 10, 1, 11);
        for (int side = -1; side <= 1; side += 2) {
            float x = side * 2.6F;
            helm.texOffs(0, 48).addBox(x - 1, -8.75F, 1.7F, 2, 3, 2)
                    .texOffs(10, 48).addBox(x - 1.5F, -9.75F, 1.2F, 3, 1, 3);
        }
        root.addOrReplaceChild("helm", helm, PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    public static boolean custom(ResourceLocation texture) {
        return texture.getNamespace().equals(ArcaneTerminus.MODID) && texture.getPath().startsWith("textures/entity/golem/");
    }

    public static void draw(CopperGolemRig rig, GolemRenderState state, PoseStack pose, MultiBufferSource buffers, int color) {
        var skin = state.props.material().texture();
        if (!custom(skin) || state.invisible) return;
        if (state.props.material() == ATGolems.INFINITY.get()) {
            InfinityGolemArmor.draw(rig, state, pose, buffers, color);
            return;
        }
        if (state.props.material() == ATGolems.NEUTRON.get()) {
            NeutronGolemArmor.draw(rig, state, pose, buffers, color);
            return;
        }
        if (state.props.material() == ATGolems.CRYSTAL_MATRIX.get()) {
            CrystalMatrixGolemArmor.draw(rig, state, pose, buffers, color);
            return;
        }
        if (state.props.material() != ATGolems.BLAZE_CUBE.get()) return;
        var out = buffers.getBuffer(RenderType.entityCutout(skin));
        pose.pushPose();
        drawBody(rig, BLAZE_ARMOR, pose, out, state.lightCoords, color);
        if (state.accessories.stream().noneMatch(a -> a.group() == GolemAccessory.Group.HAT)) {
            BLAZE_ARMOR.getChild("helm").render(pose, out, state.lightCoords, OverlayTexture.NO_OVERLAY, color);
        }
        pose.popPose();
    }

    static void drawBody(CopperGolemRig rig, ModelPart armor, PoseStack pose, VertexConsumer out, int light, int color) {
        var body = rig.root().getChild("body");
        rig.root().translateAndRotate(pose);
        for (int side = -1; side <= 1; side += 2) {
            var leg = rig.root().getChild(side < 0 ? "right_leg" : "left_leg");
            if (!leg.visible) continue;
            pose.pushPose();
            leg.translateAndRotate(pose);
            pose.translate(side * 2F / 16, 0, 0);
            armor.getChild("boot").render(pose, out, light, OverlayTexture.NO_OVERLAY, color);
            pose.popPose();
        }
        body.translateAndRotate(pose);
        armor.getChild("chest").render(pose, out, light, OverlayTexture.NO_OVERLAY, color);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            body.getChild(side < 0 ? "right_arm" : "left_arm").translateAndRotate(pose);
            pose.translate(side * 2.5F / 16, 0, 0);
            armor.getChild("arm").render(pose, out, light, OverlayTexture.NO_OVERLAY, color);
            pose.popPose();
        }
        body.getChild("head").translateAndRotate(pose);
    }
}
