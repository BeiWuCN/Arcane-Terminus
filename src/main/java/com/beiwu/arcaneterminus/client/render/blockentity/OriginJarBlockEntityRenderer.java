package com.beiwu.arcaneterminus.client.render.blockentity;

import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.beiwu.arcaneterminus.block.OriginJarBlockEntity;
import com.beiwu.arcaneterminus.client.render.blackhole.OriginBlackHoleRenderer;
import com.beiwu.arcaneterminus.client.render.blackhole.PrismBlackHoleRenderer;
import com.beiwu.arcaneterminus.client.render.blackhole.PrismWorldPass;
import com.mojang.blaze3d.vertex.PoseStack;
import committee.nova.mods.avaritia.Const;
import committee.nova.mods.avaritia.api.client.render.CCRenderState;
import committee.nova.mods.avaritia.api.client.render.CCModel;
import committee.nova.mods.avaritia.api.client.render.model.OBJParser;
import committee.nova.mods.avaritia.client.shader.AvaritiaRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.Vec3;

public final class OriginJarBlockEntityRenderer implements BlockEntityRenderer<OriginJarBlockEntity> {
    // Midpoint between the pedestal surface (1.25px) and upper rim underside (10.5px).
    private static final double CORE_CENTER_Y = (1.25 + 10.5) / (2.0 * 16.0);
    private static final float CORE_HALF_SIZE = 0.064F;
    private static final float DISK_HALF_SIZE = 0.268F;
    private static final float DISK_HALF_HEIGHT = 0.0035F;
    private CCModel fallback;

    public OriginJarBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(OriginJarBlockEntity jar, float partial, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        Vec3 center = Vec3.atBottomCenterOf(jar.getBlockPos()).add(0, CORE_CENTER_Y, 0);
        if (IrisCompat.isShadowPass()) return;
        if (renderPrism(pose, buffers, overlay) || OriginBlackHoleRenderer.enqueue(jar.getBlockPos())) return;
        pose.pushPose();
        pose.translate(0.5, CORE_CENTER_Y, 0.5);
        pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        pose.scale(0.20F, 0.20F, 0.20F);

        CCRenderState cc = CCRenderState.instance();
        cc.reset();
        cc.bind(AvaritiaRenderTypes.VOID, buffers, pose);
        cc.baseColour = 0xFFFFFFFF;
        if (fallback == null) fallback = new OBJParser(Const.rl("models/hemisphere.obj")).parse().get("model");
        fallback.render(cc);
        pose.popPose();
    }

    public static boolean renderPrism(PoseStack pose, MultiBufferSource buffers, int overlay) {
        pose.pushPose();
        pose.translate(0.5, CORE_CENTER_Y, 0.5);
        boolean rendered = PrismBlackHoleRenderer.ORIGIN_WHITE_HOLE.render(pose.last(), buffers,
                CORE_HALF_SIZE, DISK_HALF_SIZE, DISK_HALF_HEIGHT, overlay);
        pose.popPose();
        return rendered;
    }

    @Override
    public boolean shouldRenderOffScreen(OriginJarBlockEntity jar) {
        return true;
    }
}
