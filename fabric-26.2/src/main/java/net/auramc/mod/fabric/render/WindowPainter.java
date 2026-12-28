package net.auramc.mod.fabric.render;

import com.mojang.blaze3d.platform.Window;
import net.auramc.mod.draw.Canvas;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.draw.Texture;
import net.auramc.mod.draw.TextureArea;
import net.auramc.mod.fabric.mixin.gui.GuiGraphicsAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import org.joml.Matrix3x2f;

public final class WindowPainter implements Painter {

    private static final int WHITE = -1;

    private final GuiRenderState output;
    private final Font font = Minecraft.getInstance().font;
    private final int width;
    private final int height;
    private final float guiPerPixelX;
    private final float guiPerPixelY;

    public WindowPainter(GuiGraphicsExtractor graphics) {
        Window window = Minecraft.getInstance().getWindow();
        output = ((GuiGraphicsAccessor) graphics).auramc$renderState();
        width = window.getWidth();
        height = window.getHeight();
        guiPerPixelX = (float) window.getGuiScaledWidth() / width;
        guiPerPixelY = (float) window.getGuiScaledHeight() / height;
    }

    public static Canvas canvas() {
        Window window = Minecraft.getInstance().getWindow();
        return new Canvas(window.getWidth(), window.getHeight(), window.getGuiScaledWidth(), window.getGuiScaledHeight());
    }

    @Override
    public int width() {
        return width;
    }

    @Override
    public int height() {
        return height;
    }

    private Matrix3x2f transform(double x, double y, double scaleX, double scaleY) {
        return new Matrix3x2f((float) (scaleX * guiPerPixelX), 0, 0, (float) (scaleY * guiPerPixelY),
                (float) (x * guiPerPixelX), (float) (y * guiPerPixelY));
    }

    @Override
    public void fill(double x, double y, double fillWidth, double fillHeight, int argb) {
        if (fillWidth > 0 && fillHeight > 0) {
            output.addGuiElement(new ColoredRectangleRenderState(RenderPipelines.GUI, TextureSetup.noTexture(),
                    transform(x, y, fillWidth, fillHeight), 0, 0, 1, 1, argb, argb, null));
        }
    }

    @Override
    public void image(Texture texture, double x, double y, double imageWidth, double imageHeight, TextureArea area,
                      int argb) {
        blit(texture, transform(x, y, imageWidth, imageHeight), area, argb);
    }

    @Override
    public void rotatedImage(Texture texture, double centerX, double centerY, double size, double radians) {
        Matrix3x2f pose = new Matrix3x2f()
                .translate((float) (centerX * guiPerPixelX), (float) (centerY * guiPerPixelY))
                .scale(guiPerPixelX, guiPerPixelY)
                .rotate((float) radians)
                .scale((float) size, (float) size)
                .translate(-0.5f, -0.5f);
        blit(texture, pose, TextureArea.FULL, WHITE);
    }

    private void blit(Texture texture, Matrix3x2f pose, TextureArea area, int argb) {
        AbstractTexture handle = ((ClientTexture) texture).handle();
        output.addGuiElement(new BlitRenderState(RenderPipelines.GUI_TEXTURED,
                TextureSetup.singleTexture(handle.getTextureView(), handle.getSampler()), pose, 0, 0, 1, 1,
                (float) area.u0(), (float) area.u1(), (float) area.v0(), (float) area.v1(), argb, null));
    }

    @Override
    public void text(String text, double x, double y, double scale, int argb) {
        drawText(text, x, y, scale, argb, true);
    }

    @Override
    public void plainText(String text, double x, double y, double scale, int argb) {
        drawText(text, x, y, scale, argb, false);
    }

    private void drawText(String text, double x, double y, double scale, int argb, boolean shadow) {
        output.addText(new GuiTextRenderState(font, Language.getInstance().getVisualOrder(FormattedText.of(text)),
                transform(x, y, scale, scale), 0, 0, argb, 0, shadow, false, null));
    }

    @Override
    public int textWidth(String text) {
        return font.width(text);
    }
}
