package com.beiwu.arcaneterminus.client.render.blockentity;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.block.NodeAnchorBlockEntity;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.golem.GolemMeshes;
import com.leclowndu93150.thaumaturge.client.model.mesh.TTMesh;
import com.leclowndu93150.thaumaturge.client.model.mesh.TTMeshPart;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.jspecify.annotations.Nullable;

import java.io.IOException;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class NodeAnchorMeshes {
    private static final ResourceLocation MODEL = TTIds.rl("models/mesh/node_stabilizer.ttmesh");
    private static final ResourceLocation TEXTURE = ArcaneTerminus.identifier("textures/block/node_anchor.png");
    private static final RenderType BASE = RenderType.entityCutout(TEXTURE);
    private static ShaderInstance crystalShader;
    private static final RenderType CRYSTAL = RenderType.create(
            "arcane_terminus_node_anchor_crystal",
            DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> crystalShader))
                    .setTextureState(new RenderStateShard.TextureStateShard(TEXTURE, false, false))
                    .setLightmapState(RenderStateShard.LIGHTMAP)
                    .setOverlayState(RenderStateShard.OVERLAY)
                    .createCompositeState(true));

    private NodeAnchorMeshes() {
    }

    @SubscribeEvent
    public static void registerShader(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ArcaneTerminus.identifier("node_anchor_crystal"), DefaultVertexFormat.NEW_ENTITY),
                shader -> crystalShader = shader);
    }

    public static void submitMesh(float ticks, int count, PoseStack poseStack, MultiBufferSource collector, int light) {
        TTMesh mesh = GolemMeshes.get(MODEL);
        TTMeshPart lock = findPart(mesh, "lock");
        TTMeshPart piston = findPart(mesh, "piston");
        if (lock != null) {
            PoseStack.Pose lockPose = poseStack.last().copy();
            GolemMeshes.renderPart(lock, lockPose, collector.getBuffer(BASE), light, -1);
        }
        if (piston != null) {
            boolean useCrystalShader = crystalShader != null && !IrisCompat.shadersActive();
            float charge = count / (float) NodeAnchorBlockEntity.MAX_COUNT;
            for (int arm = 0; arm < 4; ++arm) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F * arm));
                poseStack.mulPose(Axis.YP.rotationDegrees(45.0F));
                poseStack.translate(0.0F, 0.0F, count / 100.0F);
                PoseStack.Pose armPose = poseStack.last().copy();
                // ~2.8 s per shimmer; every arm runs the same phase so the tips change together.
                float phase = Mth.frac(ticks * 0.018F);
                // The crystal shader cancels the green channel against red to recover this phase.
                int color = useCrystalShader
                        ? ARGB32.color(Math.round(255.0F * charge), 255, Math.round(255.0F * phase), 255)
                        : -1;
                GolemMeshes.renderPart(piston, armPose,
                        collector.getBuffer(useCrystalShader ? CRYSTAL : BASE), light, color);
                poseStack.popPose();
            }
        }
    }

    private static @Nullable TTMeshPart findPart(TTMesh mesh, String name) {
        for (TTMeshPart part : mesh.parts()) {
            if (name.equals(part.name())) {
                return part;
            }
        }
        return null;
    }
}
