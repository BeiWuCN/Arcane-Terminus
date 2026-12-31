package com.beiwu.arcaneterminus.client;

import net.minecraft.util.FastColor;

public final class IngotPalette {
    private static final int[] INGOT_COLORS = {0xFFDE5F, 0xFFAC94, 0xF973C4, 0xEF5DFF, 0xA798FF, 0x7BA1F2, 0x55D0BE, 0x8BD46E};

    private IngotPalette() {}

    public static int color(double phase) {
        double position = (phase - Math.floor(phase)) * INGOT_COLORS.length;
        int index = (int) position;
        return FastColor.ARGB32.lerp((float) (position - index),
                INGOT_COLORS[index], INGOT_COLORS[(index + 1) % INGOT_COLORS.length]);
    }
}
