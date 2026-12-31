package net.auramc.mod.client;

import net.auramc.mod.AuraMc;
import net.auramc.mod.client.adapter.Game;
import net.auramc.mod.client.gui.MenuCursor;
import net.auramc.mod.client.gui.MenuScreen;
import net.auramc.mod.client.pack.PackController;
import net.auramc.mod.client.platform.MinecraftPlatform;
import net.auramc.mod.client.platform.ResourceState;
import net.auramc.mod.client.render.hud.HudRenderer;
import net.auramc.mod.client.render.wardrobe.WardrobeRenderer;
import net.auramc.mod.hud.HudLayout;
import net.auramc.mod.pack.PackManager;
import net.auramc.mod.session.AuraSession;
import net.auramc.mod.title.AddressHistory;
import net.auramc.mod.update.ModUpdater;
import net.auramc.mod.update.ModVersion;
import net.minecraft.client.Minecraft;

import java.nio.file.Path;

public final class AuraClient {

    private static final String UPDATE_DIRECTORY = "update";

    private static AuraClient instance;

    private final ResourceState resources = new ResourceState();
    private final MenuCursor menuCursor = new MenuCursor(resources);
    private final String version;
    private final HudLayout hudLayout;
    private final MinecraftPlatform platform;
    private final AuraSession session;
    private final AddressHistory addresses;
    private final PackManager packs;
    private final PackController packController;
    private final ModUpdater updater;
    private final HudRenderer hudRenderer;
    private final WardrobeRenderer wardrobeRenderer;

    private AuraClient(ModEnvironment environment) {
        Path directory = environment.gameDirectory().resolve(AuraMc.MOD_ID);
        version = environment.modVersion();
        hudLayout = new HudLayout(directory);
        platform = new MinecraftPlatform(resources, hudLayout);
        session = new AuraSession(platform, hudLayout);
        addresses = new AddressHistory(directory);
        packs = new PackManager(directory, environment.gameDirectory(), Game.protocolVersion());
        packController = new PackController(packs, environment.sodiumLoaded());
        updater = new ModUpdater(directory.resolve(UPDATE_DIRECTORY), environment.modFile(),
                ModVersion.parse(version).orElseThrow(), environment.releaseFile());
        hudRenderer = new HudRenderer(session, hudLayout, resources);
        wardrobeRenderer = new WardrobeRenderer(session.wardrobe(), resources);
    }

    public static void start(ModEnvironment environment) {
        instance = new AuraClient(environment);
        instance.start();
    }

    public static AuraClient get() {
        return instance;
    }

    private void start() {
        AuraMc.LOGGER.info("{} {}", AuraMc.MOD_NAME, version);
        hudLayout.load();
        addresses.load();
        packs.start();
        updater.check();
    }

    public MinecraftPlatform platform() {
        return platform;
    }

    public AuraSession session() {
        return session;
    }

    public AddressHistory addresses() {
        return addresses;
    }

    public PackManager packs() {
        return packs;
    }

    public PackController packController() {
        return packController;
    }

    public ModUpdater updater() {
        return updater;
    }

    public HudRenderer hudRenderer() {
        return hudRenderer;
    }

    public WardrobeRenderer wardrobeRenderer() {
        return wardrobeRenderer;
    }

    public MenuCursor menuCursor() {
        return menuCursor;
    }

    public String version() {
        return version;
    }

    public void onResourcesReloaded() {
        resources.markReloaded();
        session.onResourcesReloaded();
    }

    public void receive(byte[] data) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            if (minecraft.player != null) {
                session.receive(data);
            }
        });
    }

    public void tick(Minecraft minecraft) {
        packController.tick(minecraft);
        if (session.menu().isOpen() && minecraft.player != null) {
            if (Game.screen() == null) {
                Game.setScreen(new MenuScreen());
            }
            session.menu().tick();
        }
    }
}
