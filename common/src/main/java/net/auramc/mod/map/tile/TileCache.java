package net.auramc.mod.map.tile;

import net.auramc.mod.AuraMc;
import net.auramc.mod.draw.Image;
import net.auramc.mod.map.MapIcon;
import net.auramc.mod.map.TileLevel;
import net.auramc.mod.platform.Platform;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;

public final class TileCache {

    private static final int MAX_BYTES = 64 << 20;
    private static final int UPLOADS_PER_FRAME = 12;
    private static final long EVICTION_AGE_MS = 3000;
    private static final int MAX_TEXTURE_SIDE = 512;
    private static final double MAX_SMOOTH_STRETCH = 1.4;
    private static final double MAX_DOUBLED_STRETCH = 2.2;
    private static final int BORDER = 1;

    private final Platform platform;
    private final TileImages images;
    private final Map<String, Tile> tiles = new LinkedHashMap<>(256, 0.75f, true);
    private final Queue<Runnable> uploads = new ConcurrentLinkedQueue<>();
    private int byteSize;
    private volatile int generation;

    public TileCache(Platform platform) {
        this.platform = platform;
        images = new TileImages(platform.resources());
    }

    public void clear() {
        generation++;
        tiles.values().stream().filter(Tile::isLoaded).forEach(tile -> tile.texture().close());
        tiles.clear();
        uploads.clear();
        byteSize = 0;
    }

    public void beginFrame() {
        for (int i = 0; i < UPLOADS_PER_FRAME; i++) {
            Runnable upload = uploads.poll();
            if (upload == null) {
                break;
            }
            upload.run();
        }
        if (byteSize > MAX_BYTES) {
            evictUnused();
        }
    }

    private void evictUnused() {
        long deadline = System.currentTimeMillis() - EVICTION_AGE_MS;
        Iterator<Tile> iterator = tiles.values().iterator();
        while (iterator.hasNext() && byteSize > MAX_BYTES) {
            Tile tile = iterator.next();
            if (tile.isLoaded() && tile.isUnusedSince(deadline)) {
                tile.texture().close();
                byteSize -= tile.byteSize();
                iterator.remove();
            }
        }
    }

    public Optional<Tile> icon(MapIcon icon) {
        return find(MapIcon.FONT + "|" + icon.glyph(), false, () -> images.glyph(MapIcon.FONT, icon.glyph()));
    }

    public Optional<Tile> mapTile(TileLevel level, int column, int row, double displaySize) {
        String key = level.font() + "|" + level.glyphAt(column, row) + "|" + column + "|" + row;
        Optional<Tile> tile = find(key, true, () -> images.bordered(level, column, row));
        if (tile.isEmpty()) {
            return tile;
        }
        int factor = enlargement(tile.get().texels(), displaySize);
        if (factor == 1) {
            return tile;
        }
        return find(key + "|x" + factor, true, () -> TileImages.enlarge(images.bordered(level, column, row), factor))
                .or(() -> tile);
    }

    private static int enlargement(int texels, double displaySize) {
        if (displaySize < texels * MAX_SMOOTH_STRETCH) {
            return 1;
        }
        int factor = displaySize < texels * MAX_DOUBLED_STRETCH ? 2 : 4;
        while (factor > 1 && texels * factor > MAX_TEXTURE_SIDE) {
            factor /= 2;
        }
        return factor;
    }

    private Optional<Tile> find(String key, boolean bordered, Supplier<Image> loader) {
        Tile tile = tiles.get(key);
        if (tile == null) {
            tile = new Tile();
            tiles.put(key, tile);
            load(tile, bordered, loader);
        }
        tile.markUsed();
        return tile.isLoaded() ? Optional.of(tile) : Optional.empty();
    }

    private void load(Tile tile, boolean bordered, Supplier<Image> loader) {
        int requested = generation;
        platform.runInBackground(() -> {
            if (requested != generation) {
                return;
            }
            images.prepare(requested);
            Image image = loadQuietly(loader);
            if (image != null) {
                uploads.add(() -> upload(tile, image, bordered, requested));
            }
        });
    }

    private static Image loadQuietly(Supplier<Image> loader) {
        try {
            return loader.get();
        } catch (RuntimeException e) {
            AuraMc.LOGGER.warn("Map tile is not readable", e);
            return null;
        }
    }

    private void upload(Tile tile, Image image, boolean bordered, int requested) {
        if (requested != generation) {
            return;
        }
        double padding = bordered ? (double) BORDER / image.width() : 0;
        int texels = bordered ? image.width() - 2 * BORDER : image.width();
        tile.load(platform.textures().create(image, bordered), padding, texels, image.byteSize());
        byteSize += image.byteSize();
    }
}
