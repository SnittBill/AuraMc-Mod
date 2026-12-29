package net.auramc.mod.client.adapter;

import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public final class TextStyles {

    private TextStyles() {
    }

    public static Style withFont(Style style, String font) {
        return style.withFont(ResourceLocation.parse(font));
    }

    public static Optional<String> customFont(Style style) {
        ResourceLocation font = style.getFont();
        return font.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE)
                ? Optional.empty()
                : Optional.of(font.toString());
    }
}
