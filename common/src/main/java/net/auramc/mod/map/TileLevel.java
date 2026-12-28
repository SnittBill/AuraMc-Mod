package net.auramc.mod.map;

import net.auramc.mod.protocol.PacketReader;

public record TileLevel(String id, int columns, int rows, String font, double originX, double originZ,
                        double spanX, double spanZ, int[][] glyphs) {

    static TileLevel read(PacketReader in, int tileSize) {
        String id = in.readString();
        int blocksPerPixel = in.readVarInt();
        int columns = in.readVarInt();
        int rows = in.readCount();
        String font = in.readString();
        double originX = in.readFloat();
        double originZ = in.readFloat();
        double pixelsPerBlockX = in.readFloat();
        double pixelsPerBlockZ = in.readFloat();
        int[][] glyphs = new int[rows][];
        for (int row = 0; row < rows; row++) {
            glyphs[row] = in.readString().codePoints().toArray();
        }
        return new TileLevel(id, columns, rows, font, originX, originZ,
                span(tileSize, pixelsPerBlockX, blocksPerPixel), span(tileSize, pixelsPerBlockZ, blocksPerPixel), glyphs);
    }

    private static double span(int tileSize, double pixelsPerBlock, int blocksPerPixel) {
        return pixelsPerBlock > 0 ? tileSize / pixelsPerBlock : tileSize * (double) blocksPerPixel;
    }

    public int glyphAt(int column, int row) {
        boolean outside = row < 0 || row >= rows || column < 0 || column >= columns || column >= glyphs[row].length;
        return outside ? 0 : glyphs[row][column];
    }

    double left(int column) {
        return originX + column * spanX;
    }

    double top(int row) {
        return originZ + row * spanZ;
    }

    int columnAt(double x) {
        return (int) Math.floor((x - originX) / spanX);
    }

    int rowAt(double z) {
        return (int) Math.floor((z - originZ) / spanZ);
    }
}
