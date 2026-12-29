package net.auramc.mod.client.render.hud;

import net.auramc.mod.client.adapter.GuiCanvas;
import net.auramc.mod.client.adapter.PreparedText;
import net.auramc.mod.client.platform.ResourceState;
import net.auramc.mod.client.render.text.CachedLine;
import net.auramc.mod.client.render.text.StyledRun;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.hud.HudBounds;
import net.auramc.mod.hud.HudElement;
import net.auramc.mod.hud.HudId;
import net.auramc.mod.hud.HudLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public final class HudParts {

    private static final double PANEL_DOT_SIZE = 2;
    private static final int LAYOUT_SLOT = 0;

    private final List<StyledRun> runs;
    private final ResourceState resources;
    private @Nullable HudMeasurement measurement;
    private int measuredGeneration;
    private @Nullable PreparedText line;
    private int lineGuiWidth;
    private boolean linePanelMoved;
    private List<String> lineLabels = List.of();

    private HudParts(List<StyledRun> runs, ResourceState resources) {
        this.runs = runs;
        this.resources = resources;
    }

    public static Optional<HudParts> find(List<StyledRun> runs, ResourceState resources) {
        boolean hasParts = runs.stream().map(StyledRun::font).anyMatch(font ->
                font.startsWith(HudFonts.LEVEL_PANEL_PREFIX) || font.equals(HudFonts.ABILITY_SLOT)
                        || font.equals(HudFonts.JETPACK));
        return hasParts ? Optional.of(new HudParts(runs, resources)) : Optional.empty();
    }

    public void draw(GuiCanvas canvas, HudContext context) {
        HudMeasurement measured = measure(context.font());
        Painter painter = canvas.painter();
        HudElement panel = placePanel(measured, context.layout(), painter);
        boolean panelMoved = panel != null && context.layout().isMoved(HudId.LEVEL_PANEL, LAYOUT_SLOT);
        List<String> labels = context.keys().labels(measured.slotNumbers());
        prepareLine(measured, context.font(), canvas.width(), panelMoved, labels);
        canvas.draw(line);
        if (panelMoved) {
            drawPanel(canvas, measured, context.font(), panel, painter);
        }
        drawKeyCaps(canvas, measured, labels, painter);
    }

    private HudMeasurement measure(Font font) {
        if (measurement == null || measuredGeneration != resources.generation()) {
            measuredGeneration = resources.generation();
            measurement = HudMeasurement.measure(runs, font);
            line = null;
        }
        return measurement;
    }

    private static @Nullable HudElement placePanel(HudMeasurement measured, HudLayout layout, Painter painter) {
        PanelGlyphs frame = measured.panelFrame();
        if (frame == null) {
            return null;
        }
        return layout.place(HudId.LEVEL_PANEL, LAYOUT_SLOT, new HudBounds(
                frame.x() * PANEL_DOT_SIZE, frame.top() * PANEL_DOT_SIZE,
                frame.width() * PANEL_DOT_SIZE, frame.height() * PANEL_DOT_SIZE, painter.width(), painter.height()));
    }

    private void prepareLine(HudMeasurement measured, Font font, int guiWidth, boolean panelMoved, List<String> labels) {
        if (line != null && lineGuiWidth == guiWidth && linePanelMoved == panelMoved && lineLabels.equals(labels)) {
            return;
        }
        lineGuiWidth = guiWidth;
        linePanelMoved = panelMoved;
        lineLabels = labels;
        line = CachedLine.prepare(remainingText(font, panelMoved, labels), measured.lineWidth(), guiWidth, true, font);
    }

    private Component remainingText(Font font, boolean panelMoved, List<String> labels) {
        MutableComponent text = Component.empty();
        Iterator<String> slotLabels = labels.iterator();
        for (StyledRun run : runs) {
            boolean drawnSeparately = AbilitySlot.isSlotMarker(run)
                    ? slotLabels.next() != null
                    : panelMoved && run.font().startsWith(HudFonts.LEVEL_PANEL_PREFIX);
            Component component = run.component();
            if (!drawnSeparately) {
                text.append(component);
                continue;
            }
            int width = font.width(component);
            if (width != 0) {
                text.append(HudFonts.space(width));
            }
        }
        return text;
    }

    private static void drawPanel(GuiCanvas canvas, HudMeasurement measured, Font font, HudElement panel,
                                  Painter painter) {
        PanelGlyphs frame = measured.panelFrame();
        float guiPerPixelX = (float) canvas.width() / painter.width();
        float guiPerPixelY = (float) canvas.height() / painter.height();
        float scaleX = (float) (PANEL_DOT_SIZE * panel.size()) * guiPerPixelX;
        float scaleY = (float) (PANEL_DOT_SIZE * panel.size()) * guiPerPixelY;
        Matrix3x2f pose = new Matrix3x2f(scaleX, 0, 0, scaleY,
                (float) (panel.x() * guiPerPixelX) - frame.x() * scaleX,
                (float) (panel.y() * guiPerPixelY) - frame.top() * scaleY);
        int layer = -1;
        for (PanelGlyphs glyphs : measured.panel()) {
            if (glyphs.layer() != layer) {
                canvas.nextLayer();
                layer = glyphs.layer();
            }
            canvas.draw(PreparedText.transformed(font, glyphs.text(), pose, glyphs.x(), glyphs.textY()));
        }
    }

    private static void drawKeyCaps(GuiCanvas canvas, HudMeasurement measured, List<String> labels,
                                    Painter painter) {
        double pixelsPerGui = (double) painter.width() / canvas.width();
        int lineLeft = canvas.width() / 2 - measured.lineWidth() / 2;
        for (int i = 0; i < labels.size(); i++) {
            if (labels.get(i) != null) {
                canvas.nextLayer();
                AbilityKeyCap.draw(painter, measured.slots().get(i), labels.get(i), lineLeft, pixelsPerGui,
                        canvas.height());
            }
        }
    }
}
