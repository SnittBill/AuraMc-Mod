package net.auramc.mod.fabric.title;

import com.mojang.blaze3d.platform.Window;
import net.auramc.mod.AuraMc;
import net.auramc.mod.fabric.AuraClient;
import net.auramc.mod.fabric.render.WindowPainter;
import net.auramc.mod.pack.PackVariant;
import net.auramc.mod.title.TitleActions;
import net.auramc.mod.title.TitleMenu;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

public final class TitleMenuController implements TitleActions {

    private final Minecraft minecraft = Minecraft.getInstance();
    private final AuraClient client = AuraClient.get();
    private final Screen screen;
    private final TitleMenu menu;

    public TitleMenuController(Screen screen) {
        this.screen = screen;
        client.packs().refresh();
        String version = AuraMc.MOD_NAME + " " + client.version() + "  -  Minecraft "
                + SharedConstants.getCurrentVersion().name();
        menu = new TitleMenu(this, new BundledPictures(), client.platform().textures(), client.packs(),
                client.updater(), version);
    }

    public void draw(GuiGraphicsExtractor graphics) {
        updatePointer();
        menu.draw(new WindowPainter(graphics));
    }

    private void updatePointer() {
        MouseHandler mouse = minecraft.mouseHandler;
        Window window = minecraft.getWindow();
        menu.movePointer(mouse.xpos() * window.getWidth() / Math.max(1, window.getScreenWidth()),
                mouse.ypos() * window.getHeight() / Math.max(1, window.getScreenHeight()));
    }

    public void click(int button) {
        updatePointer();
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            menu.press();
        }
    }

    public boolean pressKey(KeyEvent event) {
        switch (event.key()) {
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_RIGHT -> menu.moveFocus(1);
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_LEFT -> menu.moveFocus(-1);
            case GLFW.GLFW_KEY_TAB -> menu.moveFocus(event.hasShiftDown() ? -1 : 1);
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE -> menu.press();
            case GLFW.GLFW_KEY_ESCAPE -> menu.goBack();
            default -> {
                return false;
            }
        }
        return true;
    }

    public void tick() {
        if (minecraft.gui.overlay() == null) {
            menu.tick();
        }
    }

    public void close() {
        menu.close();
    }

    @Override
    public void play() {
        AuraServer.join(screen);
    }

    @Override
    public void openOptions() {
        minecraft.gui.setScreen(new OptionsScreen(screen, minecraft.options, false));
    }

    @Override
    public void quit() {
        minecraft.stop();
    }

    @Override
    public void playClickSound() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
    }

    @Override
    public void selectPack(PackVariant kind, boolean enabled) {
        client.packController().choose(kind, enabled);
    }
}
