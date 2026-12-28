package net.auramc.mod.hud;

public record HudBounds(double x, double y, double width, double height, int windowWidth, int windowHeight) {

    double freeWidth(double size) {
        return windowWidth - width * size;
    }

    double freeHeight(double size) {
        return windowHeight - height * size;
    }
}
