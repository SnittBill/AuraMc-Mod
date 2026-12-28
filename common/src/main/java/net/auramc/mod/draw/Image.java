package net.auramc.mod.draw;

public record Image(int width, int height, int[] argb) {

    public int byteSize() {
        return width * height * Integer.BYTES;
    }

    public int pixel(int x, int y) {
        return argb[y * width + x];
    }
}
