package net.auramc.mod.map.planet;

import net.auramc.mod.platform.ServerConnection;
import net.auramc.mod.protocol.ClientMessage;
import net.auramc.mod.protocol.PacketWriter;

final class MapViewReporter {

    private static final long INTERVAL_MS = 85;
    private static final double MIN_SHIFT = 0.5;

    private final ServerConnection connection;
    private long sentAt;
    private double sentX = Double.NaN;
    private double sentZ;
    private double sentScale;
    private int sentZoom = -1;

    MapViewReporter(ServerConnection connection) {
        this.connection = connection;
    }

    void reportIfDue(MapCamera camera) {
        if (System.currentTimeMillis() - sentAt >= INTERVAL_MS) {
            report(camera);
        }
    }

    void report(MapCamera camera) {
        if (isSent(camera)) {
            return;
        }
        sentAt = System.currentTimeMillis();
        sentX = camera.x();
        sentZ = camera.z();
        sentScale = camera.scaleX();
        sentZoom = camera.zoom();
        connection.send(new PacketWriter(ClientMessage.MAP_VIEW)
                .writeFloat((float) camera.x())
                .writeFloat((float) camera.z())
                .writeFloat((float) camera.scaleX())
                .writeFloat((float) camera.scaleZ())
                .writeByte(camera.zoom()));
    }

    private boolean isSent(MapCamera camera) {
        return Math.abs(sentX - camera.x()) * camera.scaleX() < MIN_SHIFT
                && Math.abs(sentZ - camera.z()) * camera.scaleZ() < MIN_SHIFT
                && sentScale == camera.scaleX()
                && sentZoom == camera.zoom();
    }
}
