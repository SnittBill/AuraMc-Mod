package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.TextureFormat;
import net.auramc.mod.AuraMc;
import net.auramc.mod.client.render.ClientTexture;
import net.auramc.mod.draw.Image;
import net.auramc.mod.draw.Texture;
import net.minecraft.client.renderer.texture.AbstractTexture;

public final class RgbaTexture extends AbstractTexture implements ClientTexture {

    private static final int USAGE_COPY_AND_SAMPLE = 5;

    private RgbaTexture(NativeImage image, boolean smooth) {
        GpuDevice device = RenderSystem.getDevice();
        texture = device.createTexture(() -> AuraMc.NETWORK_NAME, USAGE_COPY_AND_SAMPLE, TextureFormat.RGBA8,
                image.getWidth(), image.getHeight(), 1, 1);
        textureView = device.createTextureView(texture);
        sampler = RenderSystem.getSamplerCache().getClampToEdge(smooth ? FilterMode.LINEAR : FilterMode.NEAREST);
        device.createCommandEncoder().writeToTexture(texture, image);
    }

    public static Texture upload(NativeImage image, boolean smooth) {
        return new RgbaTexture(image, smooth);
    }

    public static Texture upload(Image image, boolean smooth) {
        try (NativeImage pixels = new NativeImage(image.width(), image.height(), false)) {
            for (int y = 0; y < image.height(); y++) {
                for (int x = 0; x < image.width(); x++) {
                    pixels.setPixel(x, y, image.pixel(x, y));
                }
            }
            return upload(pixels, smooth);
        }
    }

    @Override
    public AbstractTexture handle() {
        return this;
    }
}
