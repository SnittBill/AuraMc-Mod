package net.auramc.mod.client.adapter;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2f;

public record PreparedText(GuiTextRenderState state) {

    private static final int WHITE = -1;

    public static PreparedText line(Font font, FormattedCharSequence text, int x, int y, boolean shadow) {
        return create(font, text, new Matrix3x2f(), x, y, shadow);
    }

    public static PreparedText transformed(Font font, FormattedCharSequence text, Matrix3x2f pose, int x, int y) {
        return create(font, text, pose, x, y, false);
    }

    private static PreparedText create(Font font, FormattedCharSequence text, Matrix3x2f pose, int x, int y,
                                       boolean shadow) {
        return new PreparedText(new GuiTextRenderState(font, text, pose, x, y, WHITE, 0, shadow, false, null));
    }
}
