package net.auramc.mod.draw;

public final class Colors {

    public static final int OPAQUE_WHITE = 0xFFFFFFFF;
    public static final int TEXT = 0xFFECF1FA;
    public static final int TEXT_MUTED = 0xFFA9B0C2;
    public static final int TEXT_DARK = 0xFF1E1426;
    public static final int GOLD = 0xFFFFCC55;
    public static final int LAVENDER = 0xFFBF9CFF;
    public static final int LINE = 0xFF9E6EE8;
    public static final int PANEL = 0xEB201538;

    private Colors() {
    }

    public static int mix(int from, int to, double amount) {
        int mixed = 0;
        for (int shift = 0; shift < Integer.SIZE; shift += Byte.SIZE) {
            int start = from >>> shift & 0xFF;
            int end = to >>> shift & 0xFF;
            mixed |= (int) Math.round(start + (end - start) * amount) << shift;
        }
        return mixed;
    }

    public static int whiteWithOpacity(double opacity) {
        return (int) (255 * Math.clamp(opacity, 0.0, 1.0)) << 24 | 0xFFFFFF;
    }
}
