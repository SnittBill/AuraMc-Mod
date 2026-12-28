package net.auramc.mod.fabric;

import net.auramc.mod.AuraMc;
import net.auramc.mod.fabric.gui.MenuCursor;
import net.auramc.mod.fabric.gui.MenuScreen;
import net.auramc.mod.fabric.pack.PackController;
import net.auramc.mod.fabric.platform.FabricPlatform;
import net.auramc.mod.fabric.platform.ResourceState;
import net.auramc.mod.fabric.render.hud.HudRenderer;
import net.auramc.mod.fabric.render.wardrobe.WardrobeRenderer;
import net.auramc.mod.hud.HudLayout;
import net.auramc.mod.pack.PackManager;
import net.auramc.mod.session.AuraSession;
import net.auramc.mod.update.ModUpdater;
import net.auramc.mod.update.ModVersion;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;

import java.nio.file.Path;

public final class AuraClient {

    private static final String RELEASE_FILE = "auramc-mod-fabric-26.2.jar";
    private static final String UPDATE_DIRECTORY = "update";

    private static final AuraClient INSTANCE = new AuraClient();

    private final ResourceState resources = new ResourceState();
    private final FabricPlatform platform;
    private final HudLayout hudLayout;
    private final AuraSession session;
    private final PackManager packs;
    private final PackController packController;
    private final ModUpdater updater;
    private final HudRenderer hudRenderer;
    private final WardrobeRenderer wardrobeRenderer;
    private final MenuCursor menuCursor = new MenuCursor(resources);
    private final String version;

    private AuraClient() {
        Path gameDirectory = FabricLoader.getInstance().getGameDir();
        Path directory = gameDirectory.resolve(AuraMc.MOD_ID);
        ModContainer mod = FabricLoader.getInstance().getModContainer(AuraMc.MOD_ID).orElseThrow();
        version = mod.getMetadata().getVersion().getFriendlyString();
        hudLayout = new HudLayout(directory);
        platform = new FabricPlatform(resources, hudLayout);
        session = new AuraSession(platform, hudLayout);
        packs = new PackManager(directory, gameDirectory, SharedConstants.getCurrentVersion().protocolVersion());
        packController = new PackController(packs);
        updater = new ModUpdater(directory.resolve(UPDATE_DIRECTORY), mod.getOrigin().getPaths().getFirst(),
                ModVersion.parse(version).orElseThrow(), RELEASE_FILE);
        hudRenderer = new HudRenderer(session, hudLayout, resources);
        wardrobeRenderer = new WardrobeRenderer(session.wardrobe(), resources);
    }

    public static AuraClient get() {
        return INSTANCE;
    }

    void start() {
        AuraMc.LOGGER.info("{} {}", AuraMc.MOD_NAME, version);
        hudLayout.load();
        packs.start();
        updater.check();
    }

    public FabricPlatform platform() {
        return platform;
    }

    public AuraSession session() {
        return session;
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
            if (minecraft.gui.screen() == null) {
                minecraft.gui.setScreen(new MenuScreen());
            }
            session.menu().tick();
        }
    }
}
