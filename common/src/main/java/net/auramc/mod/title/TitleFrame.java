package net.auramc.mod.title;

import net.auramc.mod.draw.Canvas;
import net.auramc.mod.draw.Painter;

record TitleFrame(Painter painter, double time, double step) {

    double scale() {
        return Math.min(painter.width() / Canvas.WIDTH, painter.height() / Canvas.HEIGHT);
    }

    double top() {
        return Math.round((painter.height() - Canvas.HEIGHT * scale()) / 2);
    }

    double units(double designPixels) {
        return Math.round(designPixels * scale());
    }

    double wholeUnits(double designPixels) {
        return Math.max(1, units(designPixels));
    }
}
