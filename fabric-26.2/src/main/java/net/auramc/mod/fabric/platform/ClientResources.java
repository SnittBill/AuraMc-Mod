package net.auramc.mod.fabric.platform;

import com.mojang.blaze3d.platform.NativeImage;
import net.auramc.mod.AuraMc;
import net.auramc.mod.draw.Image;
import net.auramc.mod.platform.Resources;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

final class ClientResources implements Resources {

    @Override
    public Optional<byte[]> read(String id) {
        return Minecraft.getInstance().getResourceManager().getResource(Identifier.parse(id))
                .flatMap(resource -> read(id, resource));
    }

    private static Optional<byte[]> read(String id, Resource resource) {
        try (InputStream in = resource.open()) {
            return Optional.of(in.readAllBytes());
        } catch (IOException e) {
            AuraMc.LOGGER.warn("Resource {} is not readable", id, e);
            return Optional.empty();
        }
    }

    @Override
    public Image decode(byte[] png) {
        try (NativeImage image = NativeImage.read(png)) {
            return new Image(image.getWidth(), image.getHeight(), image.getPixels());
        } catch (IOException e) {
            throw new IllegalArgumentException("Malformed image", e);
        }
    }
}
