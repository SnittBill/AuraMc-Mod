package net.auramc.mod.client.render;

import net.minecraft.client.renderer.texture.AbstractTexture;

public record BorrowedTexture(AbstractTexture handle) implements ClientTexture {

    @Override
    public void close() {
    }
}
