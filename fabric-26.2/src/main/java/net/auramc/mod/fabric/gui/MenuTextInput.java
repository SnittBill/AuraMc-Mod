package net.auramc.mod.fabric.gui;

import net.auramc.mod.draw.Canvas;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.fabric.render.WindowPainter;
import net.auramc.mod.menu.Menu;
import net.auramc.mod.menu.TextField;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

final class MenuTextInput {

    private static final int FILL = 0xF0120E1E;
    private static final int PLACED_FILL = 0xFF120E1E;
    private static final int LINE = 0xFF8A5CF0;
    private static final int HINT_COLOR = 0x8C82A8;
    private static final int FLOATING_WIDTH = 280;
    private static final int FLOATING_HEIGHT = 18;
    private static final int FLOATING_BOTTOM_OFFSET = 40;
    private static final int FLOATING_PADDING = 6;
    private static final int PLACED_HEIGHT = 9;
    private static final int PLACED_PADDING = 12;

    private final Menu menu;
    private final Font font;
    private @Nullable EditBox box;
    private @Nullable TextField field;

    MenuTextInput(Menu menu, Font font) {
        this.menu = menu;
        this.font = font;
    }

    boolean isFocused() {
        return box != null && box.isFocused();
    }

    boolean focus() {
        if (box != null) {
            box.setFocused(true);
        }
        return box != null;
    }

    boolean click(MouseButtonEvent event, boolean doubleClick) {
        if (box == null || !box.isMouseOver(event.x(), event.y())) {
            return false;
        }
        box.setFocused(true);
        box.mouseClicked(event, doubleClick);
        return true;
    }

    boolean typeCharacter(CharacterEvent event) {
        return box != null && box.charTyped(event);
    }

    void pressKey(KeyEvent event) {
        if (box == null) {
            return;
        }
        if (event.key() != GLFW.GLFW_KEY_ENTER && event.key() != GLFW.GLFW_KEY_KP_ENTER) {
            box.keyPressed(event);
            return;
        }
        menu.submitText(box.getValue().trim());
        if (field != null && !field.isPlaced()) {
            box.setValue("");
        }
    }

    void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        TextField wanted = menu.textField();
        if (wanted == null) {
            box = null;
            field = null;
            return;
        }
        if (box == null || wanted.isPlaced() != field.isPlaced() || wanted.isPlaced() && wanted != field) {
            box = wanted.isPlaced() ? createPlaced(wanted) : createFloating(wanted, graphics);
        }
        field = wanted;
        if (wanted.isPlaced()) {
            drawPlacedFrame(new WindowPainter(graphics), wanted);
            graphics.nextStratum();
        } else {
            drawFloatingFrame(graphics);
        }
        box.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private EditBox createFloating(TextField wanted, GuiGraphicsExtractor graphics) {
        int width = Math.min(FLOATING_WIDTH, graphics.guiWidth() - FLOATING_BOTTOM_OFFSET);
        Component hint = Component.literal(wanted.hint());
        EditBox created = new EditBox(font, (graphics.guiWidth() - width) / 2,
                graphics.guiHeight() - FLOATING_BOTTOM_OFFSET, width, FLOATING_HEIGHT, hint);
        created.setMaxLength(TextField.MAX_LENGTH);
        created.setHint(hint.copy().withColor(HINT_COLOR));
        created.setFocused(true);
        return created;
    }

    private EditBox createPlaced(TextField wanted) {
        Canvas canvas = WindowPainter.canvas();
        int width = (int) (wanted.width() * canvas.guiScale()) - PLACED_PADDING;
        int centerX = (int) Math.round(canvas.toGuiX(wanted.x() + wanted.width() / 2));
        int centerY = (int) Math.round(canvas.toGuiY(wanted.y() + wanted.height() / 2));
        EditBox created = new EditBox(font, centerX - width / 2, centerY - PLACED_HEIGHT / 2, width, PLACED_HEIGHT,
                Component.literal(wanted.hint()));
        created.setBordered(false);
        created.setCentered(true);
        created.setCanLoseFocus(false);
        created.setMaxLength(wanted.maxLength());
        created.setValue(wanted.value());
        created.setFocused(true);
        return created;
    }

    private void drawFloatingFrame(GuiGraphicsExtractor graphics) {
        int left = box.getX() - FLOATING_PADDING;
        int top = box.getY() - FLOATING_PADDING;
        int right = box.getX() + box.getWidth() + FLOATING_PADDING;
        int bottom = box.getY() + FLOATING_HEIGHT + FLOATING_PADDING;
        graphics.fill(left + 2, top, right - 2, bottom, FILL);
        graphics.fill(left, top + 2, right, bottom - 2, FILL);
        graphics.fill(left + 2, top, right - 2, top + 1, LINE);
        graphics.fill(left + 2, bottom - 1, right - 2, bottom, LINE);
        graphics.fill(left, top + 2, left + 1, bottom - 2, LINE);
        graphics.fill(right - 1, top + 2, right, bottom - 2, LINE);
    }

    private static void drawPlacedFrame(Painter painter, TextField wanted) {
        Canvas canvas = WindowPainter.canvas();
        double left = canvas.toWindowX(wanted.x());
        double top = canvas.toWindowY(wanted.y());
        double right = canvas.toWindowX(wanted.x() + wanted.width());
        double bottom = canvas.toWindowY(wanted.y() + wanted.height());
        double line = Math.max(1, Math.round(2 * canvas.scale()));
        double corner = 2 * line;
        painter.fill(left + line, top + line, right - left - corner, bottom - top - corner, PLACED_FILL);
        for (double x : new double[]{left + line, right - corner}) {
            for (double y : new double[]{top + line, bottom - corner}) {
                painter.fill(x, y, line, line, LINE);
            }
        }
        painter.fill(left + corner, top, right - left - 2 * corner, line, LINE);
        painter.fill(left + corner, bottom - line, right - left - 2 * corner, line, LINE);
        painter.fill(left, top + corner, line, bottom - top - 2 * corner, LINE);
        painter.fill(right - line, top + corner, line, bottom - top - 2 * corner, LINE);
    }
}
