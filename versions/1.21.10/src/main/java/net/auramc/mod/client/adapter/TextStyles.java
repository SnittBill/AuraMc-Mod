package net.auramc.mod.client.adapter;

import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public final class TextStyles {

    private TextStyles() {
    }

    public static Style withFont(Style style, String font) {
        return style.withFont(new FontDescription.Resource(ResourceLocation.parse(font)));
    }

    public static Optional<String> customFont(Style style) {
        return style.getFont() instanceof FontDescription.Resource(ResourceLocation id)
                && !id.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE)
                ? Optional.of(id.toString())
                : Optional.empty();
    }
}
