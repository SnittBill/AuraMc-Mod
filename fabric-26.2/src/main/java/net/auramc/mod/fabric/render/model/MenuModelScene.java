package net.auramc.mod.fabric.render.model;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jspecify.annotations.Nullable;

import java.util.List;

record MenuModelScene(List<PlacedModel> models, float canvasScale, float left, float top, int width, int height)
        implements PictureInPictureRenderState {

    @Override
    public float scale() {
        return 1;
    }

    @Override
    public int x0() {
        return 0;
    }

    @Override
    public int y0() {
        return 0;
    }

    @Override
    public int x1() {
        return width;
    }

    @Override
    public int y1() {
        return height;
    }

    @Override
    public @Nullable ScreenRectangle scissorArea() {
        return null;
    }

    @Override
    public ScreenRectangle bounds() {
        return new ScreenRectangle(0, 0, width, height);
    }

    record PlacedModel(float centerX, float centerY, boolean background, RenderedModel model) {
    }
}
