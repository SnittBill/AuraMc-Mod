package net.auramc.mod.draw;

public record Area(double left, double top, double right, double bottom) {

    public static Area ofSize(double x, double y, double width, double height) {
        return new Area(x, y, x + width, y + height);
    }

    public double width() {
        return right - left;
    }

    public double height() {
        return bottom - top;
    }

    public boolean isEmpty() {
        return right <= left || bottom <= top;
    }

    public boolean contains(double x, double y) {
        return x >= left && y >= top && x < right && y < bottom;
    }

    public Area intersect(Area other) {
        return new Area(Math.max(left, other.left), Math.max(top, other.top),
                Math.min(right, other.right), Math.min(bottom, other.bottom));
    }

    public double overlap(Area other) {
        Area common = intersect(other);
        return common.isEmpty() ? 0 : common.width() * common.height();
    }
}
