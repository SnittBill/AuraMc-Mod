package net.auramc.mod.client.platform;

import net.auramc.mod.client.adapter.GameResources;

public final class ResourceState {

    private static final String MENU_FONT = "jc_lui:font/sp.json";

    private int generation;
    private Boolean serverPackLoaded;

    public int generation() {
        return generation;
    }

    public void markReloaded() {
        generation++;
        serverPackLoaded = null;
    }

    public boolean isServerPackLoaded() {
        if (serverPackLoaded == null) {
            serverPackLoaded = GameResources.exists(MENU_FONT);
        }
        return serverPackLoaded;
    }
}
