package net.auramc.mod.fabric.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class ResourceState {

    private static final Identifier MENU_FONT = Identifier.fromNamespaceAndPath("jc_lui", "font/sp.json");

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
            serverPackLoaded = exists(MENU_FONT);
        }
        return serverPackLoaded;
    }

    public static boolean exists(Identifier id) {
        return Minecraft.getInstance().getResourceManager().getResource(id).isPresent();
    }
}
