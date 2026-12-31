package com.beiwu.arcaneterminus.client.render;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import committee.nova.mods.avaritia.client.shader.AvaritiaRenderTypes;
import committee.nova.mods.avaritia.client.shader.AvaritiaShaders;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class CrucibleCosmicPass {
    private record Surface(BlockPos pos, float height, float time, int light, int overlay) {}

    private static final List<Surface> SURFACES = new ArrayList<>();
    private static final ResourceLocation MASK = ResourceLocation.withDefaultNamespace("block/snow");
    private static final float MIN = 2F / 16;
    private static final float MAX = 14F / 16;

    private CrucibleCosmicPass() {}

    public static boolean enqueue(BlockPos pos, float height, float time, int light, int overlay) {
        if (AvaritiaShaders.COSMIC_SHADER == null) return false;
        if (!IrisCompat.isShadowPass()) {
            SURFACES.add(new Surface(pos.immutable(), height, time, light, overlay));
        }
        return true;
    }

    @SubscribeEvent
    public static void afterLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || SURFACES.isEmpty()) return;
        var minecraft = Minecraft.getInstance();
        var camera = event.getCamera();
        var mask = minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(MASK);
        float u = (mask.getU0() + mask.getU1()) * 0.5F;
        float v = (mask.getV0() + mask.getV1()) * 0.5F;
        var modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        try {
            minecraft.getMainRenderTarget().bindWrite(true);
            modelView.set(event.getModelViewMatrix());
            RenderSystem.applyModelViewMatrix();
            AvaritiaShaders.cosmicYaw.set(camera.getYRot() * Mth.DEG_TO_RAD);
            AvaritiaShaders.cosmicPitch.set(-camera.getXRot() * Mth.DEG_TO_RAD);
            AvaritiaShaders.cosmicExternalScale.set(1F);
            AvaritiaShaders.cosmicOpacity.set(1F);
            if (AvaritiaShaders.cosmicUVs != null) AvaritiaShaders.cosmicUVs.set(AvaritiaShaders.COSMIC_UVS);
            var type = AvaritiaRenderTypes.COSMIC;
            for (Surface surface : SURFACES) {
                Vec3 offset = Vec3.atLowerCornerOf(surface.pos()).subtract(camera.getPosition());
                BufferBuilder vertices = Tesselator.getInstance().begin(type.mode(), type.format());
                vertex(vertices, surface, offset, MIN, MIN, u, v);
                vertex(vertices, surface, offset, MIN, MAX, u, v);
                vertex(vertices, surface, offset, MAX, MAX, u, v);
                vertex(vertices, surface, offset, MAX, MIN, u, v);
                AvaritiaShaders.cosmicTime.set(surface.time());
                type.draw(vertices.buildOrThrow());
            }
        } finally {
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
            SURFACES.clear();
        }
    }

    private static void vertex(BufferBuilder vertices, Surface surface, Vec3 offset, float x, float z, float u, float v) {
        vertices.addVertex((float) offset.x + x, (float) offset.y + surface.height(), (float) offset.z + z)
                .setColor(-1).setUv(u, v).setOverlay(surface.overlay()).setLight(surface.light()).setNormal(0F, 1F, 0F);
    }
}
