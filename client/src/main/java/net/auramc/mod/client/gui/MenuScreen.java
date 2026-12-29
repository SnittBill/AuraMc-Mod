package net.auramc.mod.client.gui;

import net.auramc.mod.AuraMc;
import net.auramc.mod.client.AuraClient;
import net.auramc.mod.client.adapter.CanvasScreen;
import net.auramc.mod.client.adapter.Game;
import net.auramc.mod.client.adapter.GuiCanvas;
import net.auramc.mod.client.adapter.KeyPress;
import net.auramc.mod.client.adapter.PointerPress;
import net.auramc.mod.client.adapter.TypedCharacter;
import net.auramc.mod.client.input.KeyCapture;
import net.auramc.mod.client.input.MenuKeys;
import net.auramc.mod.client.render.ClientFrame;
import net.auramc.mod.client.render.model.MenuModelLayer;
import net.auramc.mod.draw.Canvas;
import net.auramc.mod.frame.Frame;
import net.auramc.mod.input.MenuKey;
import net.auramc.mod.map.planet.PlanetMap;
import net.auramc.mod.menu.Menu;
import net.auramc.mod.menu.Zone;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.lwjgl.glfw.GLFW;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

public final class MenuScreen extends CanvasScreen {

    private static final int HINT_COLOR = 0x14D8C8FF;

    private final Options options = Minecraft.getInstance().options;
    private final Menu menu = AuraClient.get().session().menu();
    private final MenuCursor cursor = AuraClient.get().menuCursor();
    private final MenuKeys keys = new MenuKeys(options);
    private final FittingCamera fittingCamera = new FittingCamera();
    private final Set<MenuKey> heldDirections = EnumSet.noneOf(MenuKey.class);
    private MenuTextInput textInput = new MenuTextInput(menu);

    public MenuScreen() {
        super(AuraMc.NETWORK_NAME);
    }

    @Override
    protected void init() {
        textInput = new MenuTextInput(menu);
        Canvas canvas = WindowView.canvas();
        movePointer(WindowView.pointerX() * canvas.guiWidth() / canvas.windowWidth(),
                WindowView.pointerY() * canvas.guiHeight() / canvas.windowHeight());
    }

    @Override
    protected void movePointer(double x, double y) {
        Canvas canvas = WindowView.canvas();
        menu.movePointer(canvas.fromGuiX(x), canvas.fromGuiY(y));
    }

    @Override
    protected void draw(GuiCanvas output, int mouseX, int mouseY, float partialTick) {
        Canvas canvas = WindowView.canvas();
        PlanetMap map = menu.map();
        if (map != null) {
            drawMap(output, canvas, map);
        }
        MenuModelLayer.draw(output, canvas, menu.models());
        drawFrame(output, menu.scene());
        if (map != null) {
            output.nextLayer();
            map.drawCoordinates(output.painter(), canvas);
        }
        output.nextLayer();
        drawFrame(output, menu.overlay());
        output.nextLayer();
        drawHint(output, canvas);
        textInput.draw(output, mouseX, mouseY, partialTick);
        cursor.show(output, canvas.scale());
        fittingCamera.holdFirstPerson(Minecraft.getInstance());
    }

    private void drawMap(GuiCanvas output, Canvas canvas, PlanetMap map) {
        map.draw(output.painter(), canvas);
        map.drawMarkers((frame, dx, dy) -> {
            output.nextLayer();
            ((ClientFrame) frame).drawMoved(output, font, dx, dy);
        });
        output.nextLayer();
    }

    private void drawFrame(GuiCanvas output, Frame frame) {
        if (frame != null) {
            ((ClientFrame) frame).draw(output, font);
        }
    }

    private void drawHint(GuiCanvas output, Canvas canvas) {
        Zone zone = menu.hint();
        if (zone != null) {
            output.fill((int) Math.round(canvas.toGuiX(zone.x())), (int) Math.round(canvas.toGuiY(zone.y())),
                    (int) Math.round(canvas.toGuiX(zone.x() + zone.width())),
                    (int) Math.round(canvas.toGuiY(zone.y() + zone.height())), HINT_COLOR);
        }
    }

    @Override
    protected boolean press(PointerPress press) {
        if (menu.isCapturingKey()) {
            KeyCapture.fromMouse(press.button()).ifPresent(menu::bindKey);
            return true;
        }
        if (textInput.click(press)) {
            return true;
        }
        if (press.button() > GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            return false;
        }
        movePointer(press.x(), press.y());
        menu.press(press.button());
        return true;
    }

    @Override
    protected void release(int button) {
        menu.release(button);
    }

    @Override
    protected void scroll(int direction) {
        menu.scroll(direction);
    }

    @Override
    protected boolean typeCharacter(TypedCharacter character) {
        return textInput.isFocused() && textInput.typeCharacter(character);
    }

    @Override
    protected boolean pressKey(KeyPress press) {
        if (menu.isCapturingKey()) {
            KeyCapture.fromKeyboard(press).ifPresent(menu::bindKey);
            return true;
        }
        if (press.key() == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        if (textInput.isFocused()) {
            textInput.pressKey(press);
            return true;
        }
        if (press.matches(options.keyInventory)) {
            onClose();
            return true;
        }
        if (press.matches(options.keyChat) || press.matches(options.keyCommand)) {
            openChat(press.matches(options.keyCommand) ? "/" : "");
            return true;
        }
        Optional<MenuKey> key = keys.find(press);
        key.ifPresent(this::pressMenuKey);
        return key.isPresent();
    }

    private void openChat(String text) {
        if (!textInput.focus()) {
            Game.setScreen(Game.createChat(text));
        }
    }

    private void pressMenuKey(MenuKey key) {
        if (key.isDirection()) {
            heldDirections.add(key);
            if (menu.steerMap(heldDirections)) {
                return;
            }
        }
        menu.pressKey(key);
    }

    @Override
    protected boolean releaseKey(KeyPress press) {
        Optional<MenuKey> direction = keys.findDirection(press);
        direction.ifPresent(key -> {
            heldDirections.remove(key);
            menu.steerMap(heldDirections);
        });
        return direction.isPresent();
    }

    @Override
    public void removed() {
        cursor.hide();
        fittingCamera.restore(Minecraft.getInstance());
    }

    @Override
    public void onClose() {
        if (menu.close()) {
            super.onClose();
        }
    }
}
