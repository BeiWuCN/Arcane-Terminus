package com.beiwu.arcaneterminus.mixin.client;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.client.render.CrucibleCosmicPass;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.leclowndu93150.thaumaturge.client.render.blockentity.CrucibleRenderer;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.leclowndu93150.thaumaturge.content.crucible.BlockEntityCrucible;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import committee.nova.mods.avaritia.client.shader.AvaritiaRenderTypes;
import committee.nova.mods.avaritia.client.shader.AvaritiaShaders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CrucibleRenderer.class)
public abstract class CrucibleStarSurfaceMixin {
    @Unique
    private static final ResourceLocation arcaneTerminus$SURFACE_MASK =
            ResourceLocation.withDefaultNamespace("block/snow");
    @Unique
    private static final RenderType arcaneTerminus$IRIS_SURFACE = RenderType.entityCutoutNoCull(
            ArcaneTerminus.identifier("textures/effect/crucible_star_surface.png"));

    @Inject(method = "render(Lcom/leclowndu93150/thaumaturge/content/crucible/BlockEntityCrucible;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("HEAD"), cancellable = true)
    private void arcaneTerminus$renderStarSurface(BlockEntityCrucible crucible, float partialTick,
                                                   PoseStack poseStack, MultiBufferSource buffers,
                                                   int light, int overlay, CallbackInfo ci) {
        if (!crucible.getBlockState().is(ATBlocks.NEUTRONIUM_CRUCIBLE.get())) {
            return;
        }
        ci.cancel();
        if (crucible.getTank().getFluid().isEmpty() || crucible.getLevel() == null) {
            return;
        }

        float height = crucible.getFluidHeight();
        float min = 2.0F / 16.0F;
        float max = 14.0F / 16.0F;
        var pose = poseStack.last();
        if (IrisCompat.shadersActive() && CrucibleCosmicPass.enqueue(crucible.getBlockPos(), height,
                (crucible.getLevel().getGameTime() % Integer.MAX_VALUE) + partialTick, light, overlay)) {
            return;
        }
        if (AvaritiaShaders.COSMIC_SHADER == null) {
            float time = (crucible.getLevel().getGameTime() % 720) + partialTick;
            float u = 0.16F + 0.12F * Mth.sin(time * Mth.TWO_PI / 720.0F);
            float v = 0.16F + 0.12F * Mth.cos(time * Mth.TWO_PI / 720.0F);
            float span = 0.68F;
            var stars = buffers.getBuffer(arcaneTerminus$IRIS_SURFACE);
            arcaneTerminus$surfaceVertex(stars, pose, min, height, min, u, v, LightTexture.FULL_BRIGHT, overlay);
            arcaneTerminus$surfaceVertex(stars, pose, min, height, max, u, v + span, LightTexture.FULL_BRIGHT, overlay);
            arcaneTerminus$surfaceVertex(stars, pose, max, height, max, u + span, v + span, LightTexture.FULL_BRIGHT, overlay);
            arcaneTerminus$surfaceVertex(stars, pose, max, height, min, u + span, v, LightTexture.FULL_BRIGHT, overlay);
            return;
        }

        var minecraft = Minecraft.getInstance();
        var camera = minecraft.gameRenderer.getMainCamera();
        AvaritiaShaders.cosmicTime.set((crucible.getLevel().getGameTime() % Integer.MAX_VALUE) + partialTick);
        AvaritiaShaders.cosmicYaw.set(camera.getYRot() * Mth.DEG_TO_RAD);
        AvaritiaShaders.cosmicPitch.set(-camera.getXRot() * Mth.DEG_TO_RAD);
        AvaritiaShaders.cosmicExternalScale.set(1.0F);
        AvaritiaShaders.cosmicOpacity.set(1.0F);
        if (AvaritiaShaders.cosmicUVs != null) {
            AvaritiaShaders.cosmicUVs.set(AvaritiaShaders.COSMIC_UVS);
        }

        // Sample one near-white texel as a uniform mask for the cosmic shader.
        var mask = minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(arcaneTerminus$SURFACE_MASK);
        float u = (mask.getU0() + mask.getU1()) * 0.5F;
        float v = (mask.getV0() + mask.getV1()) * 0.5F;
        var type = AvaritiaRenderTypes.COSMIC;
        var vertices = buffers.getBuffer(type);

        arcaneTerminus$surfaceVertex(vertices, pose, min, height, min, u, v, light, overlay);
        arcaneTerminus$surfaceVertex(vertices, pose, min, height, max, u, v, light, overlay);
        arcaneTerminus$surfaceVertex(vertices, pose, max, height, max, u, v, light, overlay);
        arcaneTerminus$surfaceVertex(vertices, pose, max, height, min, u, v, light, overlay);
        if (buffers instanceof MultiBufferSource.BufferSource bufferSource) {
            bufferSource.endBatch(type);
        }
    }

    @Unique
    private static void arcaneTerminus$surfaceVertex(VertexConsumer vertices, PoseStack.Pose pose,
                                                     float x, float y, float z, float u, float v,
                                                     int light, int overlay) {
        vertices.addVertex(pose, x, y, z).setColor(255, 255, 255, 255)
                .setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
