package net.auramc.mod.client.render;

import net.auramc.mod.draw.Texture;
import net.minecraft.client.renderer.texture.AbstractTexture;

public interface ClientTexture extends Texture {

    AbstractTexture handle();
}
