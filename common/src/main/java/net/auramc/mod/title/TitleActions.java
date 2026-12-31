package net.auramc.mod.title;

import net.auramc.mod.pack.PackVariant;

public interface TitleActions {

    boolean isValidAddress(String address);

    void join(String address);

    void openOptions();

    void quit();

    void playClickSound();

    void selectPack(PackVariant kind, boolean enabled);
}
