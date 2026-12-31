package com.beiwu.arcaneterminus.client.model;

import com.leclowndu93150.thaumaturge.api.golems.accessory.GolemAccessory;
import com.leclowndu93150.thaumaturge.client.golem.CopperGolemRig;
import com.leclowndu93150.thaumaturge.client.golem.GolemRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import java.util.EnumSet;

final class InfinityGolemArmor {
    private static final float VISOR_Z = -6.1875F;
    private static final ModelPart.Cube VISOR = new ModelPart.Cube(0, 49, -4.5F, -4, -6.0625F, 9, 3, 1,
            0, 0, 0.125F, false, 64, 64, EnumSet.complementOf(EnumSet.of(Direction.NORTH)));
    private static final String[] GLINT = {"glint0", "glint1", "glint2", "glint3", "glint4", "glint5", "glint6"};
    private static final ModelPart ARMOR = bake();
    private static final int OVERLAY = OverlayTexture.NO_OVERLAY;

    private InfinityGolemArmor() {}

    private static ModelPart bake() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("helm", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-4.5F, -6, -5.5F, 9, 2, 11)
                .texOffs(40, 0).addBox(-5, -4, -5, 1, 3, 5)
                .texOffs(40, 0).addBox(4, -4, -5, 1, 3, 5), PartPose.ZERO);
        var front = EnumSet.of(Direction.NORTH);
        root.addOrReplaceChild("rim", CubeListBuilder.create()
                .texOffs(1, 50).addBox(-4.5F, -4, VISOR_Z, 9, 1, 0, front)
                .texOffs(1, 52).addBox(-4.5F, -2, VISOR_Z, 9, 1, 0, front)
                .texOffs(1, 51).addBox(-4.5F, -3, VISOR_Z, 1, 1, 0, front)
                .texOffs(9, 51).addBox(3.5F, -3, VISOR_Z, 1, 1, 0, front), PartPose.ZERO);
        // Reuse the seven glass texels so resource packs can recolour the entire sweep.
        for (int peak = 0; peak < GLINT.length; peak++) {
            var lens = CubeListBuilder.create();
            for (int pixel = 0; pixel < GLINT.length; pixel++) {
                int u = 5 + Mth.clamp(pixel - peak, -3, 3);
                lens.texOffs(u, 51).addBox(pixel - 3.5F, -3, VISOR_Z, 1, 1, 0, front);
            }
            root.addOrReplaceChild(GLINT[peak], lens, PartPose.ZERO);
        }
        root.addOrReplaceChild("arms", CubeListBuilder.create()
                .texOffs(40, 32).addBox(-2, -1.25F, -3, 4, 3, 6)
                .texOffs(40, 41).addBox(-2, 4.5F, -2.5F, 4, 4, 5), PartPose.ZERO);
        root.addOrReplaceChild("plates", CubeListBuilder.create()
                .texOffs(0, 53).addBox(-3, -5, -4, 6, 4, 1)
                .texOffs(20, 49).addBox(-3, -5.5F, 3, 6, 5, 2), PartPose.ZERO);
        root.addOrReplaceChild("upper", feather(
                "      2",
                "    233",
                "  3445 ",
                " 5566  ",
                "787    ",
                "76     "), PartPose.ZERO);
        root.addOrReplaceChild("lower", feather(
                "76   ",
                "7865 ",
                " 6543",
                "   32"), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    private static CubeListBuilder feather(String... rows) {
        var part = CubeListBuilder.create();
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                int shade = rows[y].charAt(x) - '0';
                if (shade > 0) part.texOffs(4 * shade, 60).addBox(x, y, -0.5F, 1, 1, 1);
            }
        }
        return part;
    }

    static void draw(CopperGolemRig rig, GolemRenderState state, PoseStack pose, MultiBufferSource buffers, int color) {
        var vertices = buffers.getBuffer(RenderType.entityCutout(state.props.material().texture()));
        var body = rig.root().getChild("body");
        float sweep = Mth.clamp((float) Math.sqrt(state.speedSq) * 1.5F, 0, 1);
        float phase = state.ageInTicks * 0.12F;
        float lift = Mth.sin(phase) * 0.42F;
        pose.pushPose();
        rig.root().translateAndRotate(pose);
        body.translateAndRotate(pose);
        ARMOR.getChild("plates").render(pose, vertices, state.lightCoords, OVERLAY, color);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            body.getChild(side < 0 ? "right_arm" : "left_arm").translateAndRotate(pose);
            pose.translate(side * 1.5F / 16, 0, 0);
            ARMOR.getChild("arms").render(pose, vertices, state.lightCoords, OVERLAY, color);
            pose.popPose();

            pose.pushPose();
            pose.translate(side * 8.5F / 16, (-5.5F - lift) / 16, 6.5F / 16);
            float fold = 22 + 30 * sweep - 3 * Mth.cos(phase);
            pose.mulPose(Axis.YP.rotationDegrees(side < 0 ? 180 + fold : -fold));
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(3 * Mth.sin(phase) + 12 * sweep));
            pose.translate(0, -6F / 16, 0);
            ARMOR.getChild("upper").render(pose, vertices, LightTexture.FULL_BRIGHT, OVERLAY, color);
            pose.popPose();
            pose.translate(0, 1.25F / 16, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(-4 * Mth.sin(phase) - 12 * sweep));
            ARMOR.getChild("lower").render(pose, vertices, LightTexture.FULL_BRIGHT, OVERLAY, color);
            pose.popPose();
        }
        body.getChild("head").translateAndRotate(pose);
        if (state.accessories.stream().noneMatch(a -> a.group() == GolemAccessory.Group.HAT)) {
            ARMOR.getChild("helm").render(pose, vertices, state.lightCoords, OVERLAY, color);
        }
        if (state.accessories.stream().noneMatch(a -> a.group() == GolemAccessory.Group.EYES)) {
            drawVisor(pose, vertices, color, state.ageInTicks, sweep);
        }
        pose.popPose();
    }

    private static void drawVisor(PoseStack pose, VertexConsumer vertices, int color, float age, float speed) {
        VISOR.compile(pose.last(), vertices, LightTexture.FULL_BRIGHT, OVERLAY, color);
        ARMOR.getChild("rim").render(pose, vertices, LightTexture.FULL_BRIGHT, OVERLAY, color);
        float phase = age * (Mth.TWO_PI / 64);
        float scan = Mth.sin(phase + 0.26F * speed * Mth.sin(2 * phase));
        int peak = 3 + Math.round(3 * scan);
        ARMOR.getChild(GLINT[peak]).render(pose, vertices, LightTexture.FULL_BRIGHT, OVERLAY, color);
    }
}
