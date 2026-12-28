package net.auramc.mod.menu;

import net.auramc.mod.protocol.PacketReader;

public final class FittingDoll {

    private static final int FLAG_AUTO_ROTATE = 1;
    private static final int FLAG_TURN = 1 << 1;
    private static final int FLAG_SNAP = 1 << 2;

    private static final double DEGREES_PER_PIXEL = 0.5;
    private static final double DEGREES_PER_WHEEL_STEP = 15;
    private static final double AUTO_DEGREES_PER_SECOND = 28;
    private static final double EASING_HELD = 40;
    private static final double EASING_FREE = 12;
    private static final double MAX_STEP_SECONDS = 0.25;
    private static final double NANOS_PER_SECOND = 1e9;

    private int entityId;
    private Zone zone = new Zone("", 0, 0, 0, 0);
    private boolean autoRotate;
    private boolean held;
    private double targetYaw;
    private double shownYaw;
    private long updatedAt = System.nanoTime();

    void read(PacketReader in) {
        entityId = in.readVarInt();
        int flags = in.readUnsignedByte();
        double yaw = in.readFloat();
        zone = Zone.readUnnamed(in);
        ease();
        autoRotate = (flags & FLAG_AUTO_ROTATE) != 0;
        if ((flags & FLAG_SNAP) != 0) {
            shownYaw = yaw;
            targetYaw = yaw;
        } else if ((flags & FLAG_TURN) != 0) {
            targetYaw = shownYaw + Math.IEEEremainder(yaw - shownYaw, 360);
        } else if (!autoRotate) {
            targetYaw = shownYaw;
        }
    }

    void clear() {
        entityId = 0;
        held = false;
    }

    boolean contains(double x, double y) {
        return entityId != 0 && zone.contains(x, y);
    }

    boolean isHeld() {
        return held;
    }

    void grab() {
        held = true;
        autoRotate = false;
        targetYaw = shownYaw;
    }

    void release() {
        held = false;
    }

    void drag(float dx) {
        targetYaw -= dx * DEGREES_PER_PIXEL;
    }

    void scroll(int direction) {
        autoRotate = false;
        targetYaw += direction * DEGREES_PER_WHEEL_STEP;
    }

    float targetYaw() {
        return (float) ((targetYaw % 360 + 360) % 360);
    }

    public boolean isShownBy(int id) {
        return entityId != 0 && entityId == id;
    }

    public float yaw() {
        ease();
        return (float) shownYaw;
    }

    private void ease() {
        long now = System.nanoTime();
        double seconds = Math.min(MAX_STEP_SECONDS, (now - updatedAt) / NANOS_PER_SECOND);
        updatedAt = now;
        if (autoRotate) {
            targetYaw += AUTO_DEGREES_PER_SECOND * seconds;
        }
        double easing = held ? EASING_HELD : EASING_FREE;
        shownYaw += (targetYaw - shownYaw) * (1 - Math.exp(-seconds * easing));
    }
}
