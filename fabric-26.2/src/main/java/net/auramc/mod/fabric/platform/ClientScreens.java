package net.auramc.mod.fabric.platform;

import net.auramc.mod.fabric.gui.HudEditorScreen;
import net.auramc.mod.fabric.gui.MenuScreen;
import net.auramc.mod.hud.HudLayout;
import net.auramc.mod.platform.Screens;
import net.minecraft.client.Minecraft;

final class ClientScreens implements Screens {

    private final HudLayout hudLayout;

    ClientScreens(HudLayout hudLayout) {
        this.hudLayout = hudLayout;
    }

    @Override
    public void openMenu() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.gui.screen() instanceof MenuScreen)) {
            minecraft.gui.setScreen(new MenuScreen());
        }
    }

    @Override
    public void closeMenu() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() instanceof MenuScreen) {
            minecraft.gui.setScreen(null);
        }
    }

    @Override
    public void openHudEditor() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.gui.setScreen(new HudEditorScreen(hudLayout));
        }
    }
}
