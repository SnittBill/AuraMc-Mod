package net.auramc.mod.hud;

public enum HudId {

    MINIMAP("map", "Миникарта", 0.05, 0.1),
    LEVEL_PANEL("panel", "Панель уровня", 0.25, 0.25);

    private final String key;
    private final String title;
    private final double sizeStep;
    private final double wheelStep;

    HudId(String key, String title, double sizeStep, double wheelStep) {
        this.key = key;
        this.title = title;
        this.sizeStep = sizeStep;
        this.wheelStep = wheelStep;
    }

    String key() {
        return key;
    }

    String title() {
        return title;
    }

    double wheelStep() {
        return wheelStep;
    }

    double snapSize(double size) {
        return Math.clamp(Math.round(size / sizeStep) * sizeStep, HudLayout.MIN_SIZE, HudLayout.MAX_SIZE);
    }
}
