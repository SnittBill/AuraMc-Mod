package net.auramc.mod.map;

public enum MapIcon {

    BOSS(0xE000),
    TARGET(0xE001),
    ARROW(0xE00C);

    public static final String FONT = "jc_map:icons";

    private final int glyph;

    MapIcon(int glyph) {
        this.glyph = glyph;
    }

    public int glyph() {
        return glyph;
    }
}
