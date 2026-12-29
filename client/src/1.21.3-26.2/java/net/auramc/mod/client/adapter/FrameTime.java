package net.auramc.mod.client.adapter;

import net.minecraft.client.Minecraft;

public final class FrameTime {

    private FrameTime() {
    }

    public static float partialTick(boolean frozen) {
        return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(!frozen);
    }
}
