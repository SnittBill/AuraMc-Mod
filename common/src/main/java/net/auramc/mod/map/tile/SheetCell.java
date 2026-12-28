package net.auramc.mod.map.tile;

import net.auramc.mod.draw.Image;

record SheetCell(String file, int column, int row, int columns, int rows) {

    Image cut(Image sheet) {
        int width = sheet.width() / columns;
        int height = sheet.height() / rows;
        int[] pixels = new int[width * height];
        for (int y = 0; y < height; y++) {
            int source = (row * height + y) * sheet.width() + column * width;
            System.arraycopy(sheet.argb(), source, pixels, y * width, width);
        }
        return new Image(width, height, pixels);
    }
}
