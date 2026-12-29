package net.auramc.mod.client.title;

import net.auramc.mod.AuraMc;
import net.auramc.mod.client.AuraClient;
import net.auramc.mod.client.adapter.Game;
import net.auramc.mod.client.adapter.GuiCanvas;
import net.auramc.mod.client.adapter.KeyPress;
import net.auramc.mod.client.gui.WindowView;
import net.auramc.mod.pack.PackVariant;
import net.auramc.mod.title.TitleActions;
import net.auramc.mod.title.TitleMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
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
        String version = AuraMc.MOD_NAME + " " + client.version() + "  -  Minecraft " + Game.versionName();
        menu = new TitleMenu(this, new BundledPictures(), client.platform().textures(), client.packs(),
                client.updater(), version);
    }

    public void draw(GuiCanvas canvas) {
        updatePointer();
        menu.draw(canvas.painter());
    }

    private void updatePointer() {
        menu.movePointer(WindowView.pointerX(), WindowView.pointerY());
    }

    public void click(int button) {
        updatePointer();
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            menu.press();
        }
    }

    public boolean pressKey(KeyPress press) {
        switch (press.key()) {
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_RIGHT -> menu.moveFocus(1);
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_LEFT -> menu.moveFocus(-1);
            case GLFW.GLFW_KEY_TAB -> menu.moveFocus(press.hasShift() ? -1 : 1);
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE -> menu.press();
            case GLFW.GLFW_KEY_ESCAPE -> menu.goBack();
            default -> {
                return false;
            }
        }
        return true;
    }

    public void tick() {
        if (!Game.isLoading()) {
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
        Game.setScreen(Game.createOptions(screen));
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
