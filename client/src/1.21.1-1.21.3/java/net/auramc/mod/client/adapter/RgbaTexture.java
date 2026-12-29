package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import net.auramc.mod.client.render.ClientTexture;
import net.auramc.mod.draw.Image;
import net.auramc.mod.draw.Texture;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.server.packs.resources.ResourceManager;

public final class RgbaTexture extends AbstractTexture implements ClientTexture {

    private RgbaTexture(NativeImage image, boolean smooth) {
        TextureUtil.prepareImage(getId(), 0, image.getWidth(), image.getHeight());
        image.upload(0, 0, 0, 0, 0, image.getWidth(), image.getHeight(), smooth, true, false, false);
    }

    public static Texture upload(NativeImage image, boolean smooth) {
        return new RgbaTexture(image, smooth);
    }

    public static Texture upload(Image image, boolean smooth) {
        try (NativeImage pixels = new NativeImage(image.width(), image.height(), false)) {
            for (int y = 0; y < image.height(); y++) {
                for (int x = 0; x < image.width(); x++) {
                    Pixels.set(pixels, x, y, image.pixel(x, y));
                }
            }
            return upload(pixels, smooth);
        }
    }

    @Override
    public AbstractTexture handle() {
        return this;
    }

    @Override
    public void load(ResourceManager resources) {
    }

    @Override
    public void close() {
        releaseId();
    }
}
