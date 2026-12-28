package net.auramc.mod.title;

import net.auramc.mod.pack.PackVariant;

public interface TitleActions {

    void play();

    void openOptions();

    void quit();

    void playClickSound();

    void selectPack(PackVariant kind, boolean enabled);
}
