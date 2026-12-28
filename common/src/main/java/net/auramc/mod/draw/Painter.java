package net.auramc.mod.draw;

public interface Painter {

    int width();

    int height();

    void fill(double x, double y, double width, double height, int argb);

    void image(Texture texture, double x, double y, double width, double height, TextureArea area, int argb);

    void rotatedImage(Texture texture, double centerX, double centerY, double size, double radians);

    void text(String text, double x, double y, double scale, int argb);

    void plainText(String text, double x, double y, double scale, int argb);

    int textWidth(String text);
}
