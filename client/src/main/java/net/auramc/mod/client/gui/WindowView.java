package net.auramc.mod.client.gui;

import com.mojang.blaze3d.platform.Window;
import net.auramc.mod.draw.Canvas;
import net.minecraft.client.Minecraft;

public final class WindowView {

    private WindowView() {
    }

    public static Canvas canvas() {
        Window window = Minecraft.getInstance().getWindow();
        return new Canvas(window.getWidth(), window.getHeight(), window.getGuiScaledWidth(), window.getGuiScaledHeight());
    }

    public static double pointerX() {
        Minecraft minecraft = Minecraft.getInstance();
        Window window = minecraft.getWindow();
        return minecraft.mouseHandler.xpos() * window.getWidth() / Math.max(1, window.getScreenWidth());
    }

    public static double pointerY() {
        Minecraft minecraft = Minecraft.getInstance();
        Window window = minecraft.getWindow();
        return minecraft.mouseHandler.ypos() * window.getHeight() / Math.max(1, window.getScreenHeight());
    }
}
