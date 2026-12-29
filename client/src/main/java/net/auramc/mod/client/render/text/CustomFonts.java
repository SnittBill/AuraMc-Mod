package net.auramc.mod.client.render.text;

import net.auramc.mod.client.adapter.GameResources;
import net.auramc.mod.client.adapter.TextStyles;
import net.minecraft.network.chat.Component;

import java.util.Optional;

public final class CustomFonts {

    private CustomFonts() {
    }

    public static boolean isAvailable(Component text) {
        return firstCustomFont(text).map(CustomFonts::exists).orElse(true);
    }

    private static boolean exists(String font) {
        int separator = font.indexOf(':');
        return GameResources.exists(font.substring(0, separator) + ":font/" + font.substring(separator + 1) + ".json");
    }

    private static Optional<String> firstCustomFont(Component text) {
        Optional<String> own = TextStyles.customFont(text.getStyle());
        return own.isPresent() ? own : text.getSiblings().stream()
                .map(CustomFonts::firstCustomFont)
                .flatMap(Optional::stream)
                .findFirst();
    }
}
