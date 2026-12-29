package net.auramc.mod.client.platform;

import net.auramc.mod.client.adapter.Game;
import net.auramc.mod.client.gui.HudEditorScreen;
import net.auramc.mod.client.gui.MenuScreen;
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
        if (!(Game.screen() instanceof MenuScreen)) {
            Game.setScreen(new MenuScreen());
        }
    }

    @Override
    public void closeMenu() {
        if (Game.screen() instanceof MenuScreen) {
            Game.setScreen(null);
        }
    }

    @Override
    public void openHudEditor() {
        if (Minecraft.getInstance().player != null) {
            Game.setScreen(new HudEditorScreen(hudLayout));
        }
    }
}
