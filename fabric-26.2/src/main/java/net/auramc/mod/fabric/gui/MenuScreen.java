package net.auramc.mod.fabric.gui;

import net.auramc.mod.AuraMc;
import net.auramc.mod.draw.Canvas;
import net.auramc.mod.fabric.AuraClient;
import net.auramc.mod.fabric.input.KeyCapture;
import net.auramc.mod.fabric.input.MenuKeys;
import net.auramc.mod.fabric.render.ClientFrame;
import net.auramc.mod.fabric.render.WindowPainter;
import net.auramc.mod.fabric.render.model.MenuModelLayer;
import net.auramc.mod.frame.Frame;
import net.auramc.mod.input.MenuKey;
import net.auramc.mod.map.planet.PlanetMap;
import net.auramc.mod.menu.Menu;
import net.auramc.mod.menu.Zone;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

public final class MenuScreen extends Screen {

    private static final int HINT_COLOR = 0x14D8C8FF;

    private final Menu menu = AuraClient.get().session().menu();
    private final MenuCursor cursor = AuraClient.get().menuCursor();
    private final MenuKeys keys = new MenuKeys(minecraft.options);
    private final FittingCamera fittingCamera = new FittingCamera();
    private final Set<MenuKey> heldDirections = EnumSet.noneOf(MenuKey.class);
    private MenuTextInput textInput = new MenuTextInput(menu, font);

    public MenuScreen() {
        super(Component.literal(AuraMc.NETWORK_NAME));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        textInput = new MenuTextInput(menu, font);
        MouseHandler mouse = minecraft.mouseHandler;
        movePointer(mouse.getScaledXPos(minecraft.getWindow()), mouse.getScaledYPos(minecraft.getWindow()));
    }

    private void movePointer(double guiX, double guiY) {
        Canvas canvas = WindowPainter.canvas();
        menu.movePointer(canvas.fromGuiX(guiX), canvas.fromGuiY(guiY));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Canvas canvas = WindowPainter.canvas();
        PlanetMap map = menu.map();
        if (map != null) {
            drawMap(graphics, canvas, map);
        }
        MenuModelLayer.draw(graphics, canvas, menu.models());
        drawFrame(graphics, menu.scene());
        if (map != null) {
            graphics.nextStratum();
            map.drawCoordinates(new WindowPainter(graphics), canvas);
        }
        graphics.nextStratum();
        drawFrame(graphics, menu.overlay());
        graphics.nextStratum();
        drawHint(graphics, canvas);
        textInput.draw(graphics, mouseX, mouseY, partialTick);
        graphics.requestCursor(cursor.forScale(canvas.scale()));
        fittingCamera.holdFirstPerson(minecraft);
    }

    private void drawMap(GuiGraphicsExtractor graphics, Canvas canvas, PlanetMap map) {
        map.draw(new WindowPainter(graphics), canvas);
        map.drawMarkers((frame, dx, dy) -> {
            graphics.nextStratum();
            ((ClientFrame) frame).drawMoved(graphics, font, dx, dy);
        });
        graphics.nextStratum();
    }

    private void drawFrame(GuiGraphicsExtractor graphics, Frame frame) {
        if (frame != null) {
            ((ClientFrame) frame).draw(graphics, font);
        }
    }

    private void drawHint(GuiGraphicsExtractor graphics, Canvas canvas) {
        Zone zone = menu.hint();
        if (zone != null) {
            graphics.fill((int) Math.round(canvas.toGuiX(zone.x())), (int) Math.round(canvas.toGuiY(zone.y())),
                    (int) Math.round(canvas.toGuiX(zone.x() + zone.width())),
                    (int) Math.round(canvas.toGuiY(zone.y() + zone.height())), HINT_COLOR);
        }
    }

    @Override
    public void mouseMoved(double x, double y) {
        movePointer(x, y);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (menu.isCapturingKey()) {
            KeyCapture.fromMouse(event.button()).ifPresent(menu::bindKey);
            return true;
        }
        if (textInput.click(event, doubleClick)) {
            return true;
        }
        if (event.button() > GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            return false;
        }
        movePointer(event.x(), event.y());
        menu.press(event.button());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        movePointer(event.x(), event.y());
        menu.release(event.button());
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (scrollY != 0) {
            menu.scroll(scrollY > 0 ? 1 : -1);
        }
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return textInput.isFocused() ? textInput.typeCharacter(event) : super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        Options options = minecraft.options;
        if (menu.isCapturingKey()) {
            KeyCapture.fromKeyboard(event).ifPresent(menu::bindKey);
            return true;
        }
        if (event.isEscape()) {
            onClose();
            return true;
        }
        if (textInput.isFocused()) {
            textInput.pressKey(event);
            return true;
        }
        if (options.keyInventory.matches(event)) {
            onClose();
            return true;
        }
        if (options.keyChat.matches(event) || options.keyCommand.matches(event)) {
            openChat(options.keyCommand.matches(event) ? "/" : "");
            return true;
        }
        Optional<MenuKey> key = keys.find(event);
        key.ifPresent(this::pressMenuKey);
        return key.isPresent();
    }

    private void openChat(String text) {
        if (!textInput.focus()) {
            minecraft.gui.setScreen(new ChatScreen(text, false));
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
    public boolean keyReleased(KeyEvent event) {
        Optional<MenuKey> direction = keys.findDirection(event);
        if (direction.isEmpty()) {
            return super.keyReleased(event);
        }
        heldDirections.remove(direction.get());
        menu.steerMap(heldDirections);
        return true;
    }

    @Override
    public void removed() {
        fittingCamera.restore(minecraft);
    }

    @Override
    public void onClose() {
        if (menu.close()) {
            super.onClose();
        }
    }
}
