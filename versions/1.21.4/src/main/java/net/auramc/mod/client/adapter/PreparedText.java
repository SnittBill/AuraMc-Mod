package net.auramc.mod.client.adapter;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;

public record PreparedText(Font font, FormattedCharSequence text, Matrix3x2f pose, int x, int y, boolean shadow,
                           boolean lobbyText) {

    private static final int FULL_BRIGHT = 0xF000F0;
    private static final int WHITE = -1;

    public static PreparedText line(Font font, FormattedCharSequence text, int x, int y, boolean shadow) {
        return new PreparedText(font, text, new Matrix3x2f(), x, y, shadow, LobbyTextShader.isLobbyText(text));
    }

    public static PreparedText transformed(Font font, FormattedCharSequence text, Matrix3x2f pose, int x, int y) {
        return new PreparedText(font, text, pose, x, y, false, false);
    }

    void draw(GuiGraphics graphics) {
        Matrix4f transform = new Matrix4f(graphics.pose().last().pose())
                .translate(pose.m20(), pose.m21(), 0)
                .scale(pose.m00(), pose.m11(), 1);
        Runnable drawing = () -> graphics.drawSpecial(buffers -> font.drawInBatch(text, x, y, WHITE, shadow, transform,
                buffers, Font.DisplayMode.NORMAL, 0, FULL_BRIGHT));
        if (lobbyText) {
            LobbyTextShader.get().runWith(drawing);
        } else {
            drawing.run();
        }
    }
}
