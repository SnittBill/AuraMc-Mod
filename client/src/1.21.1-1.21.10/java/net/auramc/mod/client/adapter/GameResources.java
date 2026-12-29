package net.auramc.mod.client.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.util.Optional;

public final class GameResources {

    private GameResources() {
    }

    public static Optional<Resource> find(String id) {
        return Minecraft.getInstance().getResourceManager().getResource(ResourceLocation.parse(id));
    }

    public static boolean exists(String id) {
        return find(id).isPresent();
    }
}
