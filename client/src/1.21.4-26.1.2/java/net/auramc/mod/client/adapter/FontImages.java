package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.server.packs.resources.Resource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

public final class FontImages {

    private static final FontImages INSTANCE = new FontImages();
    private static final int MAX_RESIDENT_PIXELS = 48 * 48;
    private static final int KEEP_TICKS = 100;

    private final Map<NativeImage, String> released = Collections.synchronizedMap(new IdentityHashMap<>());
    private final Map<String, ReloadedImage> reloaded = new HashMap<>();
    private int currentTick;

    private FontImages() {
    }

    public static FontImages get() {
        return INSTANCE;
    }

    public void release(NativeImage image, String file) {
        if (image.getWidth() * image.getHeight() > MAX_RESIDENT_PIXELS) {
            released.put(image, file);
            image.close();
        }
    }

    public void forget(NativeImage image) {
        released.remove(image);
    }

    public NativeImage readable(NativeImage image) {
        String file = released.get(image);
        if (file == null) {
            return image;
        }
        ReloadedImage copy = reloaded.computeIfAbsent(file, name -> new ReloadedImage(load(name, image)));
        copy.lastUsedTick = currentTick;
        return copy.image;
    }

    private static NativeImage load(String file, NativeImage original) {
        Optional<Resource> resource = GameResources.find(file);
        if (resource.isEmpty()) {
            return blank(original);
        }
        try (InputStream in = resource.get().open()) {
            NativeImage image = NativeImage.read(original.format(), in);
            if (image.getWidth() == original.getWidth() && image.getHeight() == original.getHeight()) {
                return image;
            }
            image.close();
        } catch (IOException e) {
            return blank(original);
        }
        return blank(original);
    }

    private static NativeImage blank(NativeImage original) {
        return new NativeImage(original.format(), original.getWidth(), original.getHeight(), true);
    }

    public void tick() {
        currentTick++;
        reloaded.values().removeIf(copy -> {
            boolean expired = currentTick - copy.lastUsedTick >= KEEP_TICKS;
            if (expired) {
                copy.image.close();
            }
            return expired;
        });
    }

    public void clear() {
        reloaded.values().forEach(copy -> copy.image.close());
        reloaded.clear();
    }

    private static final class ReloadedImage {

        private final NativeImage image;
        private int lastUsedTick;

        private ReloadedImage(NativeImage image) {
            this.image = image;
        }
    }
}
