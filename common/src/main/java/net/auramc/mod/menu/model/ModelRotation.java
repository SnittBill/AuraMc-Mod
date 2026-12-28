package net.auramc.mod.menu.model;

final class ModelRotation {

    private static final double DEGREES_PER_PIXEL = 1.35;
    private static final double EASING = 12;
    private static final double NANOS_PER_SECOND = 1e9;

    private final long startedAt = System.nanoTime();
    private long updatedAt = startedAt;
    private double target;
    private double shown;

    void drag(double dx) {
        target += dx * DEGREES_PER_PIXEL;
    }

    float angle(ModelMotion motion, long now) {
        shown += (target - shown) * (1 - Math.exp(-(now - updatedAt) / NANOS_PER_SECOND * EASING));
        updatedAt = now;
        return (float) (shown + motion.angle((now - startedAt) / NANOS_PER_SECOND));
    }
}
