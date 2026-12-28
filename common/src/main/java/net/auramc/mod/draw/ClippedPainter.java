package net.auramc.mod.draw;

import java.util.List;

public final class ClippedPainter {

    private static final int OPAQUE = 0xFFFFFFFF;

    private final Painter painter;
    private final List<Area> areas;

    public ClippedPainter(Painter painter, Area... areas) {
        this.painter = painter;
        this.areas = List.of(areas);
    }

    public void fill(double x, double y, double width, double height, int argb) {
        Area shape = Area.ofSize(x, y, width, height);
        for (Area area : areas) {
            Area visible = shape.intersect(area);
            if (!visible.isEmpty()) {
                painter.fill(visible.left(), visible.top(), visible.width(), visible.height(), argb);
            }
        }
    }

    public void image(Texture texture, double x, double y, double width, double height, TextureArea source) {
        Area shape = Area.ofSize(x, y, width, height);
        for (Area area : areas) {
            Area visible = shape.intersect(area);
            if (visible.isEmpty()) {
                continue;
            }
            TextureArea part = source.crop((visible.left() - x) / width, (visible.top() - y) / height,
                    (visible.right() - x) / width, (visible.bottom() - y) / height);
            painter.image(texture, visible.left(), visible.top(), visible.width(), visible.height(), part, OPAQUE);
        }
    }
}
