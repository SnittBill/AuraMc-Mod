package net.auramc.mod.title;

interface TitlePage {

    void draw(TitleWidgets widgets);

    void press(TitleButton button);

    default void tick() {
    }

    default void close() {
    }
}
