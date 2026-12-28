package net.auramc.mod.map;

public record MapProjection(double worldX, double worldZ, double scaleX, double scaleZ, double centerX, double centerY) {

    public double toScreenX(double x) {
        return centerX + (x - worldX) * scaleX;
    }

    public double toScreenY(double z) {
        return centerY + (z - worldZ) * scaleZ;
    }

    public double toWorldX(double screenX) {
        return worldX + (screenX - centerX) / scaleX;
    }

    public double toWorldZ(double screenY) {
        return worldZ + (screenY - centerY) / scaleZ;
    }
}
