package net.auramc.mod.client.title;

import com.mojang.blaze3d.platform.NativeImage;
import net.auramc.mod.AuraMc;
import net.auramc.mod.client.adapter.Pixels;
import net.auramc.mod.client.adapter.RgbaTexture;
import net.auramc.mod.draw.Texture;
import net.auramc.mod.title.TitlePictures;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.concurrent.CompletableFuture;

final class BundledPictures implements TitlePictures {

    private static final String DIRECTORY = "/auramc/title/";
    private static final String[] EXTENSIONS = {".jpg", ".png"};

    @Override
    public CompletableFuture<PendingTexture> load(String name, boolean smooth) {
        return CompletableFuture.supplyAsync(() -> read(name, smooth));
    }

    private static PendingTexture read(String name, boolean smooth) {
        try (InputStream in = open(name)) {
            return new DecodedPicture(toNativeImage(ImageIO.read(in)), smooth);
        } catch (IOException e) {
            AuraMc.LOGGER.warn("Picture {} is not readable", name, e);
            throw new UncheckedIOException(e);
        }
    }

    private static InputStream open(String name) throws IOException {
        for (String extension : EXTENSIONS) {
            InputStream in = BundledPictures.class.getResourceAsStream(DIRECTORY + name + extension);
            if (in != null) {
                return in;
            }
        }
        throw new FileNotFoundException(name);
    }

    private static NativeImage toNativeImage(BufferedImage picture) {
        int width = picture.getWidth();
        int height = picture.getHeight();
        int[] row = new int[width];
        NativeImage image = new NativeImage(width, height, false);
        for (int y = 0; y < height; y++) {
            picture.getRGB(0, y, width, 1, row, 0, width);
            for (int x = 0; x < width; x++) {
                Pixels.set(image, x, y, row[x]);
            }
        }
        return image;
    }

    private record DecodedPicture(NativeImage image, boolean smooth) implements PendingTexture {

        @Override
        public Texture upload() {
            try (image) {
                return RgbaTexture.upload(image, smooth);
            }
        }

        @Override
        public void discard() {
            image.close();
        }
    }
}
