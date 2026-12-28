package net.auramc.mod.fabric.platform;

import net.auramc.mod.fabric.network.AuraChannel;
import net.auramc.mod.fabric.render.MinecraftFrames;
import net.auramc.mod.fabric.render.RgbaTexture;
import net.auramc.mod.frame.FrameFactory;
import net.auramc.mod.hud.HudLayout;
import net.auramc.mod.io.DaemonThreads;
import net.auramc.mod.platform.Platform;
import net.auramc.mod.platform.Resources;
import net.auramc.mod.platform.Screens;
import net.auramc.mod.platform.ServerConnection;
import net.auramc.mod.platform.Textures;
import net.auramc.mod.platform.WorldView;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class FabricPlatform implements Platform {

    private final ExecutorService worker = Executors.newSingleThreadExecutor(
            DaemonThreads.named("AuraMC maps", Thread.MIN_PRIORITY));
    private final ServerConnection connection = new AuraChannel();
    private final Resources resources = new ClientResources();
    private final WorldView world = new ClientWorldView();
    private final Screens screens;
    private final FrameFactory frames;

    public FabricPlatform(ResourceState resourceState, HudLayout hudLayout) {
        screens = new ClientScreens(hudLayout);
        frames = new MinecraftFrames(resourceState);
    }

    @Override
    public ServerConnection connection() {
        return connection;
    }

    @Override
    public Screens screens() {
        return screens;
    }

    @Override
    public FrameFactory frames() {
        return frames;
    }

    @Override
    public Resources resources() {
        return resources;
    }

    @Override
    public Textures textures() {
        return RgbaTexture::upload;
    }

    @Override
    public WorldView world() {
        return world;
    }

    @Override
    public void showMessage(String message) {
        Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(Component.literal(message));
    }

    @Override
    public void runInBackground(Runnable task) {
        worker.execute(task);
    }
}
