package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.platform.NativeImage;

public final class Pixels {

    private Pixels() {
    }

    public static int[] argb(NativeImage image) {
        return image.getPixels();
    }

    public static int argb(NativeImage image, int x, int y) {
        return image.getPixel(x, y);
    }

    public static void set(NativeImage image, int x, int y, int argb) {
        image.setPixel(x, y, argb);
    }
}
