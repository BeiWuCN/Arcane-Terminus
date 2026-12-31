package com.beiwu.arcaneterminus.client.render;

import com.leclowndu93150.thaumaturge.TTIds;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public final class MatrixHalo {
    private static final ResourceLocation WHITE = TTIds.rl("textures/misc/white.png");

    private static final int FADE_TICKS = 16;
    private long seed;
    private int age;
    private int remaining;

    public interface Source {
        MatrixHalo arcaneTerminus$halo();
    }

    public void tick(boolean crafting, long start, int ticks) {
        if (crafting) {
            seed = start;
            age = ticks;
            remaining = FADE_TICKS;
        } else if (remaining > 0) {
            remaining--;
        }
    }

    public boolean visible() {
        return remaining > 0;
    }

    public void fade(PoseStack pose, long pos, float partial, float startup, float y) {
        float elapsed = FADE_TICKS - remaining + partial;
        float opacity = 1 - (float) Mth.smoothstep(elapsed / FADE_TICKS);
        render(pose, pos ^ seed, age + elapsed, startup * opacity, y, age);
    }

    public static void render(PoseStack pose, long seed, float time, float startup, float y, float growthTime) {
        float grow = (float) Mth.smoothstep(Mth.clamp(growthTime / 12, 0, 1));
        if (grow <= 0 || startup <= 0) return;
        var transform = new Matrix4f(pose.last().pose()).translate(0.5F, y, 0.5F);
        float phase = time / 20 + (Mth.murmurHash3Mixer(Long.hashCode(seed)) & 255);
        int alpha = (int) (255 * grow * startup);
        WorldGlowPass.queuePrism(WHITE, phase, (out, camera) -> {
            transform.rotate(camera.rotation()).scale(1.32F);
            vertex(out, transform, -1, -1, alpha);
            vertex(out, transform, 1, -1, alpha);
            vertex(out, transform, 1, 1, alpha);
            vertex(out, transform, -1, 1, alpha);
        });
    }

    private static void vertex(VertexConsumer out, Matrix4f pose, int x, int y, int alpha) {
        out.addVertex(pose, x, y, 0).setUv(x, y).setColor(255, 255, 255, alpha).setLight(LightTexture.FULL_BRIGHT);
    }
}
