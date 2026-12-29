package net.auramc.mod.client.pack;

import net.auramc.mod.AuraMc;
import net.auramc.mod.client.adapter.Game;
import net.auramc.mod.pack.PackManager;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

final class DownloadToast {

    private static final SystemToast.SystemToastId ID = new SystemToast.SystemToastId(6000L);
    private static final int BYTES_PER_MEGABYTE_SHIFT = 20;

    private boolean shown;

    void update(PackManager packs) {
        double progress = packs.progress();
        if (progress >= 0 && !(Game.screen() instanceof TitleScreen)) {
            shown = true;
            SystemToast.addOrUpdate(Game.toasts(), ID, Component.literal("Ресурспак " + AuraMc.NETWORK_NAME),
                    Component.literal("Скачано " + (int) (progress * 100) + "% из "
                            + (packs.totalBytes() >> BYTES_PER_MEGABYTE_SHIFT) + " МБ"));
        } else if (shown) {
            shown = false;
            SystemToast.forceHide(Game.toasts(), ID);
        }
    }
}
