package net.auramc.mod.menu;

import net.auramc.mod.frame.Frame;

import java.util.List;

final class MenuContent {

    private Frame scene;
    private Frame overlay;
    private List<Zone> sceneZones = List.of();
    private List<Zone> overlayZones = List.of();
    private boolean modal;

    void clear() {
        scene = null;
        overlay = null;
        sceneZones = List.of();
        overlayZones = List.of();
        modal = false;
    }

    void showScene(Frame frame, List<Zone> zones) {
        scene = frame;
        sceneZones = zones;
    }

    void showOverlay(Frame frame, List<Zone> zones, boolean isModal) {
        overlay = frame;
        overlayZones = zones;
        modal = isModal;
    }

    Frame scene() {
        return scene;
    }

    Frame overlay() {
        return overlay;
    }

    boolean isModal() {
        return modal;
    }

    Zone zoneAt(double x, double y) {
        Zone zone = topmost(overlayZones, x, y);
        return zone != null || modal ? zone : topmost(sceneZones, x, y);
    }

    private static Zone topmost(List<Zone> zones, double x, double y) {
        for (Zone zone : zones.reversed()) {
            if (zone.contains(x, y)) {
                return zone;
            }
        }
        return null;
    }
}
