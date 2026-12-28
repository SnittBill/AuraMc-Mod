package net.auramc.mod.map;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.ClippedPainter;
import net.auramc.mod.draw.TextureArea;
import net.auramc.mod.map.tile.Tile;
import net.auramc.mod.map.tile.TileCache;

import java.util.Optional;

public final class MapPainter {

    private static final int[] OWNER_FILL = {0x484696FF, 0x48EB3232, 0x48FFCD3C};
    private static final int[] OWNER_LINE = {0xD23878CC, 0xD2BC2828, 0xD2CCA430};

    private final ClippedPainter painter;
    private final TileCache tiles;
    private final Area view;

    public MapPainter(ClippedPainter painter, TileCache tiles, Area view) {
        this.painter = painter;
        this.tiles = tiles;
        this.view = view;
    }

    public boolean paintLevel(TileLevel level, MapProjection projection) {
        int firstColumn = Math.max(0, level.columnAt(projection.toWorldX(view.left())));
        int lastColumn = Math.min(level.columns() - 1, level.columnAt(projection.toWorldX(view.right())));
        int firstRow = Math.max(0, level.rowAt(projection.toWorldZ(view.top())));
        int lastRow = Math.min(level.rows() - 1, level.rowAt(projection.toWorldZ(view.bottom())));
        boolean complete = true;
        for (int row = firstRow; row <= lastRow; row++) {
            for (int column = firstColumn; column <= lastColumn; column++) {
                if (level.glyphAt(column, row) != 0) {
                    complete &= paintTile(level, column, row, projection);
                }
            }
        }
        return complete;
    }

    private boolean paintTile(TileLevel level, int column, int row, MapProjection projection) {
        Optional<Tile> tile = tiles.mapTile(level, column, row, level.spanX() * projection.scaleX());
        if (tile.isEmpty()) {
            return false;
        }
        double left = projection.toScreenX(level.left(column));
        double top = projection.toScreenY(level.top(row));
        double right = projection.toScreenX(level.left(column + 1));
        double bottom = projection.toScreenY(level.top(row + 1));
        painter.image(tile.get().texture(), left, top, right - left, bottom - top,
                TextureArea.inset(tile.get().padding()));
        return true;
    }

    public void paintSectors(Iterable<Sector> sectors, MapProjection projection, double line) {
        sectors.forEach(sector -> paintSector(sector, projection, line));
    }

    private void paintSector(Sector sector, MapProjection projection, double line) {
        double left = projection.toScreenX(sector.minX());
        double top = projection.toScreenY(sector.minZ());
        double width = projection.toScreenX(sector.maxX()) - left;
        double height = projection.toScreenY(sector.maxZ()) - top;
        int owner = Math.min(OWNER_FILL.length - 1, sector.owner());
        painter.fill(left, top, width, height, OWNER_FILL[owner]);
        painter.fill(left, top, width, line, OWNER_LINE[owner]);
        painter.fill(left, top + height - line, width, line, OWNER_LINE[owner]);
        painter.fill(left, top + line, line, height - 2 * line, OWNER_LINE[owner]);
        painter.fill(left + width - line, top + line, line, height - 2 * line, OWNER_LINE[owner]);
    }
}
