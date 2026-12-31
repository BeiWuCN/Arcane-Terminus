package com.beiwu.arcaneterminus.client.model;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.compat.gauntlet.GauntletTier;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FastColor.ABGR32;
import net.minecraft.util.FastColor.ARGB32;
import net.neoforged.fml.ModList;

public final class GauntletPartSprites implements SpriteSource {
    public static final SpriteSourceType TYPE = new SpriteSourceType(MapCodec.unit(new GauntletPartSprites()));
    private static final int[][] PLATE_SAMPLES = {
            {6, 4}, {9, 3}, {12, 5},
            {4, 6}, {9, 7}, {12, 8},
            {3, 11}, {10, 12}, {11, 9}
    };
    private static final ResourceLocation PLATE = ArcaneTerminus.identifier("item/infinity_plate");

    @Override
    public SpriteSourceType type() {
        return TYPE;
    }

    @Override
    public void run(ResourceManager resources, Output output) {
        if (!ModList.get().isLoaded(GauntletTier.MOD)) return;
        for (var tier : GauntletTier.values()) {
            add(resources, output, "focus_setting", "iron", tier);
            add(resources, output, "finger_caps", "iron", tier);
            add(resources, output, "magic_circuit_inlay", "quartz", tier);
        }
    }

    private static void add(ResourceManager resources, Output output, String part, String material, GauntletTier tier) {
        var source = ResourceLocation.fromNamespaceAndPath(GauntletTier.MOD, "item/" + part + "_" + material);
        var target = ArcaneTerminus.identifier("item/" + part + "_" + tier.getSerializedName());
        var override = resources.getResource(TEXTURE_ID_CONVERTER.idToFile(target));
        if (override.isPresent() && override.get().sourcePackId().startsWith("file/")) return;
        var base = resources.getResource(TEXTURE_ID_CONVERTER.idToFile(source));
        if (base.isEmpty()) return;
        boolean setting = part.equals("focus_setting");
        if (tier == GauntletTier.INFINITY) {
            resources.getResource(TEXTURE_ID_CONVERTER.idToFile(PLATE)).ifPresent(plate ->
                    output.add(target, loader -> {
                        try (var shape = loader.loadSprite(source, base.get());
                             var palette = loader.loadSprite(PLATE, plate)) {
                            if (shape == null || palette == null) return null;
                            return animate(target, shape, palette, setting);
                        }
                    }));
        } else {
            output.add(target, loader -> {
                var sprite = loader.loadSprite(target, base.get());
                if (sprite != null) recolor(sprite, tier == GauntletTier.CRYSTAL_MATRIX, setting);
                return sprite;
            });
        }
    }

    private static SpriteContents animate(ResourceLocation target, SpriteContents shape,
                                          SpriteContents plate, boolean setting) {
        var mask = shape.getOriginalImage();
        var palette = plate.getOriginalImage();
        int width = shape.width(), height = shape.height();
        int columns = palette.getWidth() / plate.width(), rows = palette.getHeight() / plate.height();
        var frames = new NativeImage(width * columns, height * rows, false);
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                int left = col * plate.width(), top = row * plate.height();
                int[] colors = new int[PLATE_SAMPLES.length];
                for (int i = 0; i < colors.length; i++) {
                    int px = left + PLATE_SAMPLES[i][0] * plate.width() / 16;
                    int py = top + PLATE_SAMPLES[i][1] * plate.height() / 16;
                    colors[i] = palette.getPixelRGBA(px, py);
                }
                for (int y = 0; y < height; y++) {
                    float v = (y + 0.5F) * 2 / height;
                    int offset = (int) v * 3;
                    for (int x = 0; x < width; x++) {
                        int pixel = mask.getPixelRGBA(x, y);
                        float u = (x + 0.5F) * 2 / width;
                        int i = offset + (int) u;
                        float fraction = u - (int) u;
                        int color = ARGB32.lerp(v - (int) v,
                                ARGB32.lerp(fraction, colors[i], colors[i + 1]),
                                ARGB32.lerp(fraction, colors[i + 3], colors[i + 4]));
                        float shade = setting ? Math.min(1, brightness(pixel) * 2.05F) : (float) Math.sqrt(brightness(pixel));
                        int rgb = ARGB32.lerp(shade, 0x130B12, color);
                        frames.setPixelRGBA(col * width + x, row * height + y, ABGR32.color(ABGR32.alpha(pixel), rgb));
                    }
                }
            }
        }
        return new SpriteContents(target, new FrameSize(width, height), frames, plate.metadata());
    }

    private static float brightness(int pixel) {
        return (ABGR32.red(pixel) + ABGR32.green(pixel) + ABGR32.blue(pixel)) / 765F;
    }

    private static void recolor(SpriteContents sprite, boolean crystal, boolean setting) {
        var image = sprite.getOriginalImage();
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int pixel = image.getPixelRGBA(x, y);
                int alpha = ABGR32.alpha(pixel);
                if (alpha == 0) continue;
                float value = brightness(pixel);
                if (setting) value = Math.min(1F, value * 1.6F);
                int rgb;
                if (crystal) {
                    rgb = value < 0.5F
                            ? ARGB32.lerp(value * 2, 0x031419, 0x307E79)
                            : ARGB32.lerp(value * 2 - 1, 0x307E79, 0xB8FFFA);
                } else {
                    rgb = value < 0.6F
                            ? ARGB32.lerp(value / 0.6F, 0x050508, 0x35353C)
                            : ARGB32.lerp((value - 0.6F) / 0.4F, 0x35353C, 0xA2A6BC);
                }
                image.setPixelRGBA(x, y, ABGR32.color(alpha, ABGR32.fromArgb32(rgb)));
            }
        }
    }
}
