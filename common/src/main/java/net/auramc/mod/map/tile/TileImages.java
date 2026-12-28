package net.auramc.mod.map.tile;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.auramc.mod.draw.Image;
import net.auramc.mod.map.TileLevel;
import net.auramc.mod.platform.Resources;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

final class TileImages {

    private static final int MAX_SHEETS = 12;
    private static final String DEFAULT_NAMESPACE = "minecraft";

    private final Resources resources;
    private final Map<String, Map<Integer, SheetCell>> fonts = new HashMap<>();
    private final Map<String, Image> sheets = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Image> eldest) {
            return size() > MAX_SHEETS;
        }
    };
    private int generation;

    TileImages(Resources resources) {
        this.resources = resources;
    }

    void prepare(int requestedGeneration) {
        if (generation != requestedGeneration) {
            generation = requestedGeneration;
            fonts.clear();
            sheets.clear();
        }
    }

    Image glyph(String font, int glyph) {
        SheetCell cell = glyph == 0 ? null : fonts.computeIfAbsent(font, this::readFont).get(glyph);
        Image sheet = cell == null ? null : sheet(cell.file());
        return sheet == null ? null : cell.cut(sheet);
    }

    private Image sheet(String file) {
        Image sheet = sheets.get(file);
        if (sheet == null) {
            sheet = resources.read(resourceId(file, "textures/", "")).map(resources::decode).orElse(null);
            if (sheet != null) {
                sheets.put(file, sheet);
            }
        }
        return sheet;
    }

    Image bordered(TileLevel level, int column, int row) {
        Image tile = glyph(level.font(), level.glyphAt(column, row));
        if (tile == null) {
            return null;
        }
        Image left = neighbour(level, column - 1, row);
        Image right = neighbour(level, column + 1, row);
        Image above = neighbour(level, column, row - 1);
        Image below = neighbour(level, column, row + 1);
        int width = tile.width() + 2;
        int height = tile.height() + 2;
        int[] pixels = new int[width * height];
        for (int y = 0; y < tile.height(); y++) {
            double along = (y + 0.5) / tile.height();
            int start = (y + 1) * width;
            System.arraycopy(tile.argb(), y * tile.width(), pixels, start + 1, tile.width());
            pixels[start] = left == null
                    ? tile.pixel(0, y)
                    : left.pixel(left.width() - 1, (int) (along * left.height()));
            pixels[start + width - 1] = right == null
                    ? tile.pixel(tile.width() - 1, y)
                    : right.pixel(0, (int) (along * right.height()));
        }
        int lastRow = (height - 1) * width;
        for (int x = 0; x < tile.width(); x++) {
            double along = (x + 0.5) / tile.width();
            pixels[x + 1] = above == null
                    ? tile.pixel(x, 0)
                    : above.pixel((int) (along * above.width()), above.height() - 1);
            pixels[lastRow + x + 1] = below == null
                    ? tile.pixel(x, tile.height() - 1)
                    : below.pixel((int) (along * below.width()), 0);
        }
        pixels[0] = pixels[1];
        pixels[width - 1] = pixels[width - 2];
        pixels[lastRow] = pixels[lastRow + 1];
        pixels[lastRow + width - 1] = pixels[lastRow + width - 2];
        return new Image(width, height, pixels);
    }

    private Image neighbour(TileLevel level, int column, int row) {
        return glyph(level.font(), level.glyphAt(column, row));
    }

    static Image enlarge(Image bordered, int factor) {
        if (bordered == null) {
            return null;
        }
        int width = (bordered.width() - 2) * factor + 2;
        int height = (bordered.height() - 2) * factor + 2;
        int[] pixels = new int[width * height];
        for (int y = 0; y < height; y++) {
            int sourceY = enlargedSource(y, height, bordered.height(), factor);
            for (int x = 0; x < width; x++) {
                pixels[y * width + x] = bordered.pixel(enlargedSource(x, width, bordered.width(), factor), sourceY);
            }
        }
        return new Image(width, height, pixels);
    }

    private static int enlargedSource(int position, int size, int sourceSize, int factor) {
        if (position == 0) {
            return 0;
        }
        return position == size - 1 ? sourceSize - 1 : 1 + (position - 1) / factor;
    }

    private Map<Integer, SheetCell> readFont(String font) {
        Map<Integer, SheetCell> cells = new HashMap<>();
        resources.read(resourceId(font, "font/", ".json"))
                .map(json -> JsonParser.parseString(new String(json, StandardCharsets.UTF_8)).getAsJsonObject())
                .ifPresent(json -> json.getAsJsonArray("providers").forEach(provider -> readProvider(provider, cells)));
        return cells;
    }

    private static void readProvider(JsonElement element, Map<Integer, SheetCell> cells) {
        JsonObject provider = element.getAsJsonObject();
        if (!"bitmap".equals(provider.get("type").getAsString())) {
            return;
        }
        String file = provider.get("file").getAsString();
        JsonArray rows = provider.getAsJsonArray("chars");
        for (int row = 0; row < rows.size(); row++) {
            int[] glyphs = rows.get(row).getAsString().codePoints().toArray();
            for (int column = 0; column < glyphs.length; column++) {
                if (glyphs[column] != 0) {
                    cells.putIfAbsent(glyphs[column], new SheetCell(file, column, row, glyphs.length, rows.size()));
                }
            }
        }
    }

    private static String resourceId(String id, String directory, String suffix) {
        int separator = id.indexOf(':');
        String namespace = separator < 0 ? DEFAULT_NAMESPACE : id.substring(0, separator);
        return namespace + ":" + directory + id.substring(separator + 1) + suffix;
    }
}
