package com.beiwu.arcaneterminus.client.model;

import com.leclowndu93150.thaumaturge.api.golems.accessory.GolemAccessory;
import com.leclowndu93150.thaumaturge.client.golem.CopperGolemRig;
import com.leclowndu93150.thaumaturge.client.golem.GolemRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

final class CrystalMatrixGolemArmor {
    private static final ModelPart ARMOR = bake();
    private static final int OVERLAY = OverlayTexture.NO_OVERLAY;

    private CrystalMatrixGolemArmor() {}

    private static ModelPart bake() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("helm", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-4.5F, -5.75F, -5.5F, 9, 2, 11)
                .texOffs(12, 36).addBox(-1.5F, -6.5F, -1.5F, 3, 1, 3), PartPose.ZERO);
        root.addOrReplaceChild("ears", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-4.96F, -4.2F, -1.5F, 1, 3, 3)
                .texOffs(0, 36).addBox(3.96F, -4.2F, -1.5F, 1, 3, 3), PartPose.ZERO);
        root.addOrReplaceChild("crystal", CubeListBuilder.create()
                .texOffs(40, 46).addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3), PartPose.ZERO);
        root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-3, -6, -3.75F, 6, 5, 1), PartPose.ZERO);
        root.addOrReplaceChild("cuff", CubeListBuilder.create()
                .texOffs(40, 36).addBox(-2, 3.5F, -2.5F, 4, 4, 5), PartPose.ZERO);
        root.addOrReplaceChild("shoe", CubeListBuilder.create()
                .texOffs(40, 55).addBox(-1.5F, 3, -2.75F, 3, 2, 2), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    static void draw(CopperGolemRig rig, GolemRenderState state, PoseStack pose, MultiBufferSource buffers, int color) {
        var out = buffers.getBuffer(RenderType.entityCutout(state.props.material().texture()));
        var body = rig.root().getChild("body");
        int light = state.lightCoords;
        pose.pushPose();
        rig.root().translateAndRotate(pose);
        for (int side = -1; side <= 1; side += 2) {
            var leg = rig.root().getChild(side < 0 ? "right_leg" : "left_leg");
            if (!leg.visible) continue;
            pose.pushPose();
            leg.translateAndRotate(pose);
            pose.translate(side * 2F / 16, 0, 0);
            ARMOR.getChild("shoe").render(pose, out, light, OVERLAY, color);
            pose.popPose();
        }
        body.translateAndRotate(pose);
        ARMOR.getChild("chest").render(pose, out, light, OVERLAY, color);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            body.getChild(side < 0 ? "right_arm" : "left_arm").translateAndRotate(pose);
            pose.translate(side * 2F / 16, 0, 0);
            ARMOR.getChild("cuff").render(pose, out, light, OVERLAY, color);
            pose.popPose();
        }
        body.getChild("head").translateAndRotate(pose);
        if (state.accessories.stream().noneMatch(a -> a.group() == GolemAccessory.Group.EYES)) {
            ARMOR.getChild("ears").render(pose, out, light, OVERLAY, color);
        }
        if (state.accessories.stream().noneMatch(a -> a.group() == GolemAccessory.Group.HAT)) {
            ARMOR.getChild("helm").render(pose, out, light, OVERLAY, color);
            float age = state.ageInTicks;
            float x = age % 230 * Mth.TWO_PI / 230;
            float y = age % 160 * Mth.TWO_PI / 160 + 28 * Mth.DEG_TO_RAD;
            float z = age % 350 * Mth.TWO_PI / 350;
            float lift = 10 + 0.25F * Mth.sin(age * Mth.TWO_PI / 64);
            pose.translate(0, -lift / 16, 0);
            pose.mulPose(new Quaternionf().rotationYXZ(y, x, -z));
            ARMOR.getChild("crystal").render(pose, out, light, OVERLAY, color);
        }
        pose.popPose();
    }
}
