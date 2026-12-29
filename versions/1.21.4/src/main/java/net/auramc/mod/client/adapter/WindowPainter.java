package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.auramc.mod.client.render.ClientTexture;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.draw.Texture;
import net.auramc.mod.draw.TextureArea;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

final class WindowPainter implements Painter {

    private static final int FULL_BRIGHT = 0xF000F0;
    private static final int WHITE = -1;

    private final Font font = Minecraft.getInstance().font;
    private final GuiGraphics graphics;
    private final Matrix4f base;
    private final int width;
    private final int height;
    private final float guiPerPixelX;
    private final float guiPerPixelY;
    private @Nullable BufferBuilder batch;
    private @Nullable AbstractTexture batchTexture;

    WindowPainter(GuiGraphics graphics) {
        Window window = Minecraft.getInstance().getWindow();
        this.graphics = graphics;
        base = new Matrix4f(graphics.pose().last().pose());
        width = window.getWidth();
        height = window.getHeight();
        guiPerPixelX = (float) window.getGuiScaledWidth() / width;
        guiPerPixelY = (float) window.getGuiScaledHeight() / height;
    }

    @Override
    public int width() {
        return width;
    }

    @Override
    public int height() {
        return height;
    }

    private BufferBuilder batch(@Nullable AbstractTexture texture) {
        if (batch == null || batchTexture != texture) {
            flush();
            graphics.flush();
            batchTexture = texture;
            batch = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, texture == null
                    ? DefaultVertexFormat.POSITION_COLOR
                    : DefaultVertexFormat.POSITION_TEX_COLOR);
        }
        return batch;
    }

    void flush() {
        if (batch == null) {
            return;
        }
        MeshData mesh = batch.build();
        batch = null;
        if (mesh == null) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        if (batchTexture == null) {
            RenderSystem.setShader(CoreShaders.POSITION_COLOR);
        } else {
            RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);
            RenderSystem.setShaderTexture(0, batchTexture.getId());
        }
        BufferUploader.drawWithShader(mesh);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private VertexConsumer vertex(BufferBuilder output, double x, double y) {
        return output.addVertex(base, (float) (x * guiPerPixelX), (float) (y * guiPerPixelY), 0);
    }

    @Override
    public void fill(double x, double y, double fillWidth, double fillHeight, int argb) {
        if (fillWidth <= 0 || fillHeight <= 0) {
            return;
        }
        BufferBuilder output = batch(null);
        vertex(output, x, y).setColor(argb);
        vertex(output, x, y + fillHeight).setColor(argb);
        vertex(output, x + fillWidth, y + fillHeight).setColor(argb);
        vertex(output, x + fillWidth, y).setColor(argb);
    }

    @Override
    public void image(Texture texture, double x, double y, double imageWidth, double imageHeight, TextureArea area,
                      int argb) {
        BufferBuilder output = batch(((ClientTexture) texture).handle());
        float left = (float) area.u0();
        float top = (float) area.v0();
        float right = (float) area.u1();
        float bottom = (float) area.v1();
        vertex(output, x, y).setUv(left, top).setColor(argb);
        vertex(output, x, y + imageHeight).setUv(left, bottom).setColor(argb);
        vertex(output, x + imageWidth, y + imageHeight).setUv(right, bottom).setColor(argb);
        vertex(output, x + imageWidth, y).setUv(right, top).setColor(argb);
    }

    @Override
    public void rotatedImage(Texture texture, double centerX, double centerY, double size, double radians) {
        BufferBuilder output = batch(((ClientTexture) texture).handle());
        double alongX = size / 2 * Math.cos(radians);
        double alongY = size / 2 * Math.sin(radians);
        vertex(output, centerX - alongX + alongY, centerY - alongY - alongX).setUv(0, 0).setColor(WHITE);
        vertex(output, centerX - alongX - alongY, centerY - alongY + alongX).setUv(0, 1).setColor(WHITE);
        vertex(output, centerX + alongX - alongY, centerY + alongY + alongX).setUv(1, 1).setColor(WHITE);
        vertex(output, centerX + alongX + alongY, centerY + alongY - alongX).setUv(1, 0).setColor(WHITE);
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
        flush();
        Matrix4f pose = new Matrix4f(base)
                .translate((float) (x * guiPerPixelX), (float) (y * guiPerPixelY), 0)
                .scale((float) (scale * guiPerPixelX), (float) (scale * guiPerPixelY), 1);
        FormattedCharSequence line = Language.getInstance().getVisualOrder(FormattedText.of(text));
        graphics.drawSpecial(buffers -> font.drawInBatch(line, 0, 0, argb, shadow, pose, buffers,
                Font.DisplayMode.SEE_THROUGH, 0, FULL_BRIGHT));
    }

    @Override
    public int textWidth(String text) {
        return font.width(text);
    }
}
