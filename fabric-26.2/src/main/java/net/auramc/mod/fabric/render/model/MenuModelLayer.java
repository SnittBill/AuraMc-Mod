package net.auramc.mod.fabric.render.model;

import net.auramc.mod.AuraMc;
import net.auramc.mod.draw.Canvas;
import net.auramc.mod.fabric.mixin.gui.GuiGraphicsAccessor;
import net.auramc.mod.menu.model.MenuModel;
import net.auramc.mod.menu.model.MenuModels;
import net.auramc.mod.menu.model.ModelKind;
import net.auramc.mod.menu.model.ModelPanel;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class MenuModelLayer {

    private static final int BACKDROP = 0xFF080A0F;
    private static final double BACKDROP_LEFT = 60;
    private static final double BACKDROP_TOP = 50;
    private static final double BACKDROP_RIGHT = 1860;
    private static final double BACKDROP_BOTTOM = 1030;
    private static final double PANEL_REACH = 0.53;

    private MenuModelLayer() {
    }

    public static void draw(GuiGraphicsExtractor graphics, Canvas canvas, MenuModels menuModels) {
        if (menuModels.models().isEmpty() && menuModels.panels().isEmpty()) {
            return;
        }
        if (!menuModels.models().isEmpty()) {
            fill(graphics, canvas, BACKDROP_LEFT, BACKDROP_TOP, BACKDROP_RIGHT, BACKDROP_BOTTOM, BACKDROP);
        }
        for (ModelPanel panel : menuModels.panels()) {
            double reachX = panel.width() * PANEL_REACH;
            double reachY = panel.height() * PANEL_REACH;
            fill(graphics, canvas, panel.centerX() - reachX, panel.centerY() - reachY,
                    panel.centerX() + reachX, panel.centerY() + reachY, panel.argb());
        }
        List<MenuModelScene.PlacedModel> placed = placeModels(menuModels.models());
        if (!placed.isEmpty()) {
            double pixelsPerGui = canvas.windowWidth() / canvas.guiWidth();
            ((GuiGraphicsAccessor) graphics).auramc$renderState().addPicturesInPictureState(new MenuModelScene(placed,
                    (float) canvas.scale(), (float) (canvas.toGuiX(0) * pixelsPerGui),
                    (float) (canvas.toGuiY(0) * pixelsPerGui), graphics.guiWidth(), graphics.guiHeight()));
        }
        graphics.nextStratum();
    }

    private static void fill(GuiGraphicsExtractor graphics, Canvas canvas, double left, double top, double right,
                             double bottom, int argb) {
        graphics.fill((int) Math.round(canvas.toGuiX(left)), (int) Math.round(canvas.toGuiY(top)),
                (int) Math.round(canvas.toGuiX(right)), (int) Math.round(canvas.toGuiY(bottom)), argb);
    }

    private static List<MenuModelScene.PlacedModel> placeModels(List<MenuModel> models) {
        long now = System.nanoTime();
        List<MenuModelScene.PlacedModel> placed = new ArrayList<>(models.size());
        for (MenuModel model : models) {
            extract(model, model.angle(now)).ifPresent(rendered -> placed.add(new MenuModelScene.PlacedModel(
                    model.centerX(), model.centerY(), model.kind() == ModelKind.BACKGROUND_ITEM, rendered)));
        }
        return placed;
    }

    private static Optional<RenderedModel> extract(MenuModel model, float angle) {
        try {
            if (model.renderable() == null) {
                model.setRenderable(ModelSourceFactory.create(model));
            }
            return ((ModelSource) model.renderable()).extract(model, angle);
        } catch (RuntimeException e) {
            AuraMc.LOGGER.warn("Menu model {} is not renderable", model.key(), e);
            model.setRenderable(ModelSource.UNAVAILABLE);
            return Optional.empty();
        }
    }
}
