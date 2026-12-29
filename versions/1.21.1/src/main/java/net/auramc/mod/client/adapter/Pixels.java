package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.platform.NativeImage;

import java.util.Arrays;

public final class Pixels {

    private static final int GREEN_AND_ALPHA = 0xFF00FF00;
    private static final int LOW_BYTE = 0xFF;

    private Pixels() {
    }

    public static int[] argb(NativeImage image) {
        return Arrays.stream(image.getPixelsRGBA()).map(Pixels::swapRedAndBlue).toArray();
    }

    public static int argb(NativeImage image, int x, int y) {
        return swapRedAndBlue(image.getPixelRGBA(x, y));
    }

    public static void set(NativeImage image, int x, int y, int argb) {
        image.setPixelRGBA(x, y, swapRedAndBlue(argb));
    }

    private static int swapRedAndBlue(int color) {
        return color & GREEN_AND_ALPHA | (color & LOW_BYTE) << 16 | color >> 16 & LOW_BYTE;
    }
}
