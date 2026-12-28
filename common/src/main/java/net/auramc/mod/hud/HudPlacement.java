package net.auramc.mod.hud;

final class HudPlacement {

    double x;
    double y;
    double size = 1;
    int slot;

    boolean isValid() {
        return isFraction(x) && isFraction(y) && size >= HudLayout.MIN_SIZE && size <= HudLayout.MAX_SIZE;
    }

    private static boolean isFraction(double value) {
        return value >= 0 && value <= 1;
    }
}
