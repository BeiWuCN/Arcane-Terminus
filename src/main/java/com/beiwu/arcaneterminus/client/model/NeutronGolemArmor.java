package com.beiwu.arcaneterminus.client.model;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.api.golems.accessory.GolemAccessory;
import com.leclowndu93150.thaumaturge.client.golem.CopperGolemRig;
import com.leclowndu93150.thaumaturge.client.golem.GolemRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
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

final class NeutronGolemArmor {
    private static final ResourceLocation MASK = ArcaneTerminus.identifier("textures/entity/golem/neutron_mask.png");
    private static final ModelPart ARMOR = bake();
    private static final int OVERLAY = OverlayTexture.NO_OVERLAY;

    private NeutronGolemArmor() {}

    private static ModelPart bake() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var helm = CubeListBuilder.create()
                .texOffs(1, 1).addBox(-4.5F, -6.5F, -5.5F, 9, 1, 10.6F)
                .texOffs(1, 14).addBox(-5, -5.5F, -5.52F, 10, 1, 10.75F);
        var mask = CubeListBuilder.create()
                .texOffs(1, 27).addBox(-4, -5.5F, -6.13F, 8, 1.15F, 1.45F)
                .texOffs(27, 27).addBox(-3.99F, -4.35F, -6.24F, 7.98F, 2.6F, 1.53F)
                .texOffs(1, 43).addBox(-3, -1.75F, -6.43F, 6, 0.5F, 1.58F)
                .texOffs(1, 43).addBox(-2, -1.25F, -6.43F, 4, 1, 1.58F)
                .texOffs(1, 43).addBox(-1, -0.25F, -6.43F, 2, 1, 0.77F)
                .texOffs(23, 43).addBox(-1, 0.75F, -6.65F, 2, 0.75F, 0.98F);
        var eyes = CubeListBuilder.create().texOffs(39, 43).addBox(-1.5F, -3.15F, -6.28F, 3, 1.13F, 0.09F);
        for (int side = -1; side <= 1; side += 2) {
            helm.texOffs(1, 27).addBox(side * 4.5F - 0.5F, -4.5F, -5.4F, 1, 3.45F, 9.9F)
                    .texOffs(1, 14).addBox(side * 5.25F - 0.25F, -4.55F, -3.8F, 0.5F, 2.8F, 4.8F);
            mask.texOffs(1, 14).addBox(side * 4.5F - 0.5F, -5.5F, -6.3F, 1, 3.25F, 0.94F)
                    .texOffs(23, 43).addBox(side * 3.5F - 0.5F, -2.25F, -6.52F, 1, 1, 1.82F)
                    .texOffs(23, 43).addBox(side * 2.5F - 0.5F, -1.25F, -6.59F, 1, 1, 1.89F)
                    .texOffs(23, 43).addBox(side * 1.5F - 0.5F, -0.25F, -6.62F, 1, 1, 1.92F);
            eyes.texOffs(39, 43).addBox(side * 2.5F - 1, -4, -6.28F, 2, 1.13F, 0.09F);
        }
        root.addOrReplaceChild("helm", helm, PartPose.ZERO);
        root.addOrReplaceChild("mask", mask, PartPose.ZERO);
        root.addOrReplaceChild("eyes", eyes, PartPose.ZERO);
        root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(24, 49).addBox(-4, -6, -4, 8, 5, 1)
                .texOffs(36, 11).addBox(-2, -5, -5, 4, 4, 1)
                .texOffs(24, 55).addBox(-4, -6, 3, 8, 5, 1)
                .texOffs(0, 57).addBox(-4, -1, -3, 8, 1, 6, new CubeDeformation(0.15F, 0, 0.15F)), PartPose.ZERO);
        root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(42, 30).addBox(-2.5F, -1, -3, 5, 4, 6)
                .texOffs(42, 40).addBox(-2, -2, -2.5F, 4, 1, 5)
                .texOffs(42, 46).addBox(-2.5F, 4, -3, 5, 5, 6), PartPose.ZERO);
        root.addOrReplaceChild("boot", CubeListBuilder.create()
                .texOffs(42, 57).addBox(-2, 3, -3, 4, 2, 5, new CubeDeformation(-0.04F, 0, 0.05F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    static void draw(CopperGolemRig rig, GolemRenderState state, PoseStack pose, MultiBufferSource buffers, int color) {
        var out = buffers.getBuffer(RenderType.entityCutout(state.props.material().texture()));
        int light = state.lightCoords;
        pose.pushPose();
        GolemArmor.drawBody(rig, ARMOR, pose, out, light, color);
        var metal = buffers.getBuffer(RenderType.entityCutout(MASK));
        if (state.accessories.stream().noneMatch(a -> a.group() == GolemAccessory.Group.HAT)) {
            ARMOR.getChild("helm").render(pose, metal, light, OVERLAY, color);
        }
        if (state.accessories.stream().noneMatch(a -> a.group() == GolemAccessory.Group.EYES)) {
            ARMOR.getChild("mask").render(pose, metal, light, OVERLAY, color);
            ARMOR.getChild("eyes").render(pose, buffers.getBuffer(RenderType.eyes(MASK)), light, OVERLAY, color);
        }
        pose.popPose();
    }
}
