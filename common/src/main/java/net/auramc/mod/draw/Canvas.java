package net.auramc.mod.draw;

public record Canvas(int windowWidth, int windowHeight, double guiWidth, double guiHeight) {

    public static final double WIDTH = 1920;
    public static final double HEIGHT = 1080;
    public static final double CENTER_X = WIDTH / 2;
    public static final double CENTER_Y = HEIGHT / 2;

    public double scale() {
        return Math.min(windowHeight / HEIGHT, windowWidth / WIDTH);
    }

    public double guiScale() {
        return scale() * guiWidth / windowWidth;
    }

    public float fromGuiX(double guiX) {
        double windowX = guiX * windowWidth / guiWidth;
        return (float) Math.clamp((windowX - windowWidth * 0.5) / scale() + CENTER_X, 0, WIDTH - 1);
    }

    public float fromGuiY(double guiY) {
        double windowY = guiY * windowHeight / guiHeight;
        return (float) Math.clamp((windowY - top()) / scale(), 0, HEIGHT - 1);
    }

    public double toGuiX(double x) {
        return toWindowX(x) * guiWidth / windowWidth;
    }

    public double toGuiY(double y) {
        return toWindowY(y) * guiHeight / windowHeight;
    }

    public double toWindowX(double x) {
        return windowWidth * 0.5 + (x - CENTER_X) * scale();
    }

    public double toWindowY(double y) {
        return top() + y * scale();
    }

    private double top() {
        return Math.floor((windowHeight - HEIGHT * scale()) * 0.5 + 0.5);
    }
}
