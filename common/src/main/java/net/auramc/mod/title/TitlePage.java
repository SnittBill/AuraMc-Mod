package net.auramc.mod.title;

import java.util.Optional;

interface TitlePage {

    void draw(TitleWidgets widgets);

    void press(TitleButton button);

    default Optional<AddressField> textInput() {
        return Optional.empty();
    }

    default Optional<TitleButton> defaultButton() {
        return Optional.empty();
    }

    default void tick() {
    }

    default void close() {
    }
}
