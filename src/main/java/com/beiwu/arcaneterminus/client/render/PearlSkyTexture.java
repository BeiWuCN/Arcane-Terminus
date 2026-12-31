package com.beiwu.arcaneterminus.client.render;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

@EventBusSubscriber(modid = ArcaneTerminus.MODID, value = Dist.CLIENT)
public final class PearlSkyTexture extends AbstractTexture {
    private static final ResourceLocation SKY = ArcaneTerminus.identifier("dynamic/pearl_sky");
    private static final RenderType LAYER = RenderType.entityCutoutNoCull(SKY);
    private static PearlSkyTexture instance;
    private static boolean requested;
    private TextureTarget target;

    private PearlSkyTexture() {}

    public static RenderType request() {
        requested = true;
        return instance == null || instance.target == null ? null : LAYER;
    }

    // Iris replaces the shader in the hand pass. Share one shader result across visible pearls.
    @SubscribeEvent
    public static void beginFrame(RenderFrameEvent.Pre event) {
        if (!requested) return;
        requested = false;
        var mc = Minecraft.getInstance();
        var stars = PearlStarRenderType.layer();
        if (mc.level == null || stars == null) return;
        if (instance == null) {
            instance = new PearlSkyTexture();
            mc.getTextureManager().register(SKY, instance);
        }
        try {
            if (instance.target == null) {
                instance.target = new TextureTarget(384, 384, false, Minecraft.ON_OSX);
            }
            var dest = instance.target;
            dest.setClearColor(0.04F, 0.02F, 0.09F, 1F);
            dest.clear(Minecraft.ON_OSX);
            dest.bindWrite(true);
            var quad = Tesselator.getInstance().begin(stars.mode(), stars.format());
            quad.addVertex(-1, -1, 0).setUv(0, 0);
            quad.addVertex(1, -1, 0).setUv(1, 0);
            quad.addVertex(1, 1, 0).setUv(1, 1);
            quad.addVertex(-1, 1, 0).setUv(0, 1);
            stars.draw(quad.buildOrThrow());
        } finally {
            mc.getMainRenderTarget().bindWrite(true);
        }
    }

    @Override
    public int getId() {
        return target == null ? NOT_ASSIGNED : target.getColorTextureId();
    }

    @Override
    public void load(ResourceManager resources) {
        close();
    }

    @Override
    public void close() {
        if (target != null) {
            target.destroyBuffers();
            target = null;
        }
    }
}
