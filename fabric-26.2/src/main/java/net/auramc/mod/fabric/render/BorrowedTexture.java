package net.auramc.mod.fabric.render;

import net.minecraft.client.renderer.texture.AbstractTexture;

public record BorrowedTexture(AbstractTexture handle) implements ClientTexture {

    @Override
    public void close() {
    }
}
