package net.auramc.mod.fabric.render.text;

import net.auramc.mod.fabric.platform.ResourceState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public final class CustomFonts {

    private CustomFonts() {
    }

    public static boolean isAvailable(Component text) {
        return firstCustomFont(text)
                .map(font -> ResourceState.exists(font.withPath(path -> "font/" + path + ".json")))
                .orElse(true);
    }

    private static Optional<Identifier> firstCustomFont(Component text) {
        if (text.getStyle().getFont() instanceof FontDescription.Resource(Identifier id) && isCustom(id)) {
            return Optional.of(id);
        }
        Stream<Optional<Identifier>> siblings = text.getSiblings().stream().map(CustomFonts::firstCustomFont);
        return siblings.map(font -> font.orElse(null)).filter(Objects::nonNull).findFirst();
    }

    private static boolean isCustom(Identifier font) {
        return !font.getNamespace().equals(Identifier.DEFAULT_NAMESPACE);
    }
}
