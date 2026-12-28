package net.auramc.mod.map.planet;

import net.auramc.mod.draw.Canvas;
import net.auramc.mod.map.MapProjection;
import net.auramc.mod.map.Planet;

import java.util.List;

final class MapCamera {

    private static final double ZOOM_DURATION_MS = 220;
    private static final double DRAG_SMOOTHING = 18;
    private static final double PUSH_EASING = 12;
    private static final double INERTIA_EASING = 5;
    private static final double FLIGHT_EASING = 9;
    private static final double MIN_SPEED = 4;
    private static final double ARRIVAL_DISTANCE = 0.3;

    private final Planet planet;
    private final List<ZoomStep> steps;

    private int zoom;
    private double x;
    private double z;
    private double scaleX;
    private double scaleZ;
    private double halfWidth = Canvas.CENTER_X;
    private double halfHeight = Canvas.CENTER_Y;

    private boolean flying;
    private double flightX;
    private double flightZ;

    private boolean zooming;
    private long zoomStartedAt;
    private double startScaleX;
    private double startScaleZ;
    private double anchorX;
    private double anchorY;
    private double anchorWorldX;
    private double anchorWorldZ;

    private boolean dragged;
    private double velocityX;
    private double velocityY;
    private double pullX;
    private double pullY;

    MapCamera(Planet planet, double x, double z, int zoom, List<ZoomStep> steps) {
        this.planet = planet;
        this.steps = steps;
        this.x = x;
        this.z = z;
        this.zoom = Math.min(zoom, steps.size() - 1);
        scaleX = steps.get(this.zoom).scaleX();
        scaleZ = steps.get(this.zoom).scaleZ();
    }

    double x() {
        return x;
    }

    double z() {
        return z;
    }

    double scaleX() {
        return scaleX;
    }

    double scaleZ() {
        return scaleZ;
    }

    int zoom() {
        return zoom;
    }

    double halfWidth() {
        return halfWidth;
    }

    double halfHeight() {
        return halfHeight;
    }

    boolean isFlying() {
        return flying;
    }

    boolean isDragged() {
        return dragged;
    }

    boolean isOverview() {
        return scaleX < 1 || zoom == 0 && steps.getFirst().scaleX() < 1;
    }

    double toCanvasX(double worldX) {
        return Canvas.CENTER_X + (worldX - x) * scaleX;
    }

    double toCanvasY(double worldZ) {
        return Canvas.CENTER_Y + (worldZ - z) * scaleZ;
    }

    double toWorldX(double canvasX) {
        return x + (canvasX - Canvas.CENTER_X) / scaleX;
    }

    double toWorldZ(double canvasY) {
        return z + (canvasY - Canvas.CENTER_Y) / scaleZ;
    }

    MapProjection projection(double pixelScale, double windowX, double windowY) {
        return new MapProjection(x, z, scaleX * pixelScale, scaleZ * pixelScale, windowX, windowY);
    }

    void resize(double newHalfWidth, double newHalfHeight) {
        halfWidth = newHalfWidth;
        halfHeight = newHalfHeight;
    }

    void grab() {
        dragged = true;
        flying = false;
        pullX = 0;
        pullY = 0;
        stopMoving();
    }

    void drag(double dx, double dy) {
        if (dragged) {
            pullX += dx;
            pullY += dy;
        }
    }

    void release() {
        dragged = false;
    }

    void halt() {
        dragged = false;
        flying = false;
    }

    void cancelFlight() {
        flying = false;
    }

    void flyTo(double targetX, double targetZ, int targetZoom) {
        stopMoving();
        if (targetZoom >= 0 && targetZoom < steps.size() && targetZoom != zoom) {
            startZoom(targetZoom, Canvas.CENTER_X, Canvas.CENTER_Y);
        }
        flying = true;
        flightX = targetX;
        flightZ = targetZ;
    }

    void zoomBy(int direction, double canvasX, double canvasY) {
        int target = Math.clamp(zoom + Integer.signum(direction), 0, steps.size() - 1);
        if (target != zoom) {
            startZoom(target, canvasX, canvasY);
        }
    }

    private void startZoom(int target, double canvasX, double canvasY) {
        zoom = target;
        flying = false;
        stopMoving();
        startScaleX = scaleX;
        startScaleZ = scaleZ;
        anchorX = canvasX;
        anchorY = canvasY;
        anchorWorldX = toWorldX(canvasX);
        anchorWorldZ = toWorldZ(canvasY);
        zoomStartedAt = System.currentTimeMillis();
        zooming = true;
    }

    private void stopMoving() {
        velocityX = 0;
        velocityY = 0;
    }

    void advance(double seconds, MapPush push) {
        if (zooming) {
            advanceZoom();
        }
        if (dragged) {
            advanceDrag(seconds);
        } else {
            advanceMotion(seconds, push);
            if (flying) {
                advanceFlight(seconds);
            }
        }
        x = clampX(x);
        z = clampZ(z);
    }

    private void advanceZoom() {
        double progress = Math.min(1, (System.currentTimeMillis() - zoomStartedAt) / ZOOM_DURATION_MS);
        double eased = 1 - Math.pow(1 - progress, 3);
        scaleX = startScaleX * Math.pow(steps.get(zoom).scaleX() / startScaleX, eased);
        scaleZ = startScaleZ * Math.pow(steps.get(zoom).scaleZ() / startScaleZ, eased);
        if (!flying) {
            x = anchorWorldX - (anchorX - Canvas.CENTER_X) / scaleX;
            z = anchorWorldZ - (anchorY - Canvas.CENTER_Y) / scaleZ;
        }
        zooming = progress < 1;
    }

    private void advanceDrag(double seconds) {
        x -= pullX / scaleX;
        z -= pullY / scaleZ;
        double smoothing = Math.min(1, seconds * DRAG_SMOOTHING);
        velocityX += (-pullX / seconds - velocityX) * smoothing;
        velocityY += (-pullY / seconds - velocityY) * smoothing;
        pullX = 0;
        pullY = 0;
    }

    private void advanceMotion(double seconds, MapPush push) {
        double easing = 1 - Math.exp(-seconds * (push.isActive() ? PUSH_EASING : INERTIA_EASING));
        velocityX += (push.x() - velocityX) * easing;
        velocityY += (push.y() - velocityY) * easing;
        if (!push.isActive() && Math.hypot(velocityX, velocityY) < MIN_SPEED) {
            stopMoving();
        }
        x += velocityX * seconds / scaleX;
        z += velocityY * seconds / scaleZ;
    }

    private void advanceFlight(double seconds) {
        double easing = 1 - Math.exp(-seconds * FLIGHT_EASING);
        x += (clampX(flightX) - x) * easing;
        z += (clampZ(flightZ) - z) * easing;
        boolean arrived = Math.abs(clampX(flightX) - x) * scaleX < ARRIVAL_DISTANCE
                && Math.abs(clampZ(flightZ) - z) * scaleZ < ARRIVAL_DISTANCE;
        if (!zooming && arrived) {
            flying = false;
        }
    }

    private double clampX(double value) {
        double margin = halfWidth / scaleX;
        return clampOrCenter(value, planet.minX() + margin, planet.maxX() - margin, planet.centerX());
    }

    private double clampZ(double value) {
        double margin = halfHeight / scaleZ;
        return clampOrCenter(value, planet.minZ() + margin, planet.maxZ() - margin, planet.centerZ());
    }

    private static double clampOrCenter(double value, double min, double max, double center) {
        return min > max ? center : Math.clamp(value, min, max);
    }
}
