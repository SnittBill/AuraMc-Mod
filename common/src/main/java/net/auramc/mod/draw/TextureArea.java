package net.auramc.mod.draw;

public record TextureArea(double u0, double v0, double u1, double v1) {

    public static final TextureArea FULL = new TextureArea(0, 0, 1, 1);

    public static TextureArea inset(double padding) {
        return new TextureArea(padding, padding, 1 - padding, 1 - padding);
    }

    public TextureArea crop(double left, double top, double right, double bottom) {
        double width = u1 - u0;
        double height = v1 - v0;
        return new TextureArea(u0 + left * width, v0 + top * height, u0 + right * width, v0 + bottom * height);
    }
}
