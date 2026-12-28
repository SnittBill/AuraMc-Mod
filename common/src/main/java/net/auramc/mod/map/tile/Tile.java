package net.auramc.mod.map.tile;

import net.auramc.mod.draw.Texture;

public final class Tile {

    private Texture texture;
    private double padding;
    private int texels;
    private int byteSize;
    private long usedAt;

    void load(Texture loadedTexture, double loadedPadding, int loadedTexels, int loadedByteSize) {
        texture = loadedTexture;
        padding = loadedPadding;
        texels = loadedTexels;
        byteSize = loadedByteSize;
    }

    void markUsed() {
        usedAt = System.currentTimeMillis();
    }

    boolean isLoaded() {
        return texture != null;
    }

    boolean isUnusedSince(long time) {
        return usedAt <= time;
    }

    int texels() {
        return texels;
    }

    int byteSize() {
        return byteSize;
    }

    public Texture texture() {
        return texture;
    }

    public double padding() {
        return padding;
    }
}
