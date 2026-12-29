package net.auramc.mod.client.adapter;

import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public final class TextStyles {

    private TextStyles() {
    }

    public static Style withFont(Style style, String font) {
        return style.withFont(new FontDescription.Resource(Identifier.parse(font)));
    }

    public static Optional<String> customFont(Style style) {
        return style.getFont() instanceof FontDescription.Resource(Identifier id)
                && !id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)
                ? Optional.of(id.toString())
                : Optional.empty();
    }
}
