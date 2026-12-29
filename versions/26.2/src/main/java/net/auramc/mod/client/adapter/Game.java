package net.auramc.mod.client.adapter;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public final class Game {

    private Game() {
    }

    public static int protocolVersion() {
        return SharedConstants.getCurrentVersion().protocolVersion();
    }

    public static String versionName() {
        return SharedConstants.getCurrentVersion().name();
    }

    public static @Nullable Screen screen() {
        return Minecraft.getInstance().gui.screen();
    }

    public static void setScreen(@Nullable Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }

    public static boolean isLoading() {
        return Minecraft.getInstance().gui.overlay() != null;
    }

    public static ToastManager toasts() {
        return Minecraft.getInstance().gui.toastManager();
    }

    public static void showChatMessage(Component message) {
        Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(message);
    }

    public static Screen createChat(String text) {
        return new ChatScreen(text, false);
    }

    public static Screen createOptions(Screen parent) {
        return new OptionsScreen(parent, Minecraft.getInstance().options, false);
    }
}
