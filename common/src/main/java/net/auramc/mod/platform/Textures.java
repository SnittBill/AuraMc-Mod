package net.auramc.mod.platform;

import net.auramc.mod.draw.Image;
import net.auramc.mod.draw.Texture;

@FunctionalInterface
public interface Textures {

    Texture create(Image image, boolean smooth);
}
