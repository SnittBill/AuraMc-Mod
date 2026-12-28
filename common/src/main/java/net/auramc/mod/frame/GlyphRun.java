package net.auramc.mod.frame;

import net.auramc.mod.protocol.PacketReader;

import java.util.List;

public record GlyphRun(String font, int color, int shadow, int decoration, String text) {

    public static final int UNSET = 0x01000000;
    public static final String DEFAULT_FONT = "";
    public static final int BOLD = 1;
    public static final int ITALIC = 1 << 1;
    public static final int UNDERLINED = 1 << 2;
    public static final int STRIKETHROUGH = 1 << 3;
    public static final int OBFUSCATED = 1 << 4;

    private static final int HAS_COLOR = 1;
    private static final int HAS_SHADOW = 1 << 1;
    private static final int HAS_DECORATION = 1 << 2;
    private static final int FONT_SHIFT = 3;

    private static final int POSITIONED = 0x800000;
    private static final int X_MASK = 0xFFF;
    private static final int X_ORIGIN = 1024;
    private static final int X_LIMIT = 2000;
    private static final int Y_MASK = 0x7FF;
    private static final int Y_SHIFT = 12;
    private static final int Y_ORIGIN = 512;
    private static final int Y_LIMIT = 1535;

    static GlyphRun read(PacketReader in, List<String> fonts) {
        int header = in.readVarInt();
        int fontNumber = header >>> FONT_SHIFT;
        String font = fontNumber == 0 ? DEFAULT_FONT : fonts.get(fontNumber - 1);
        int color = (header & HAS_COLOR) != 0 ? in.readRgb() : UNSET;
        int shadow = (header & HAS_SHADOW) != 0 ? in.readArgb() : UNSET;
        int decoration = (header & HAS_DECORATION) != 0 ? in.readUnsignedByte() : 0;
        return new GlyphRun(font, color, shadow, decoration, in.readString());
    }

    public boolean has(int decorationFlag) {
        return (decoration & decorationFlag) != 0;
    }

    public int colorMovedBy(int dx, int dy) {
        if (color == UNSET || (color & POSITIONED) == 0) {
            return color;
        }
        int x = (color & X_MASK) - X_ORIGIN + dx;
        int y = (color >> Y_SHIFT & Y_MASK) - Y_ORIGIN + dy;
        boolean outside = x < -X_ORIGIN || x >= X_LIMIT || y < -Y_ORIGIN || y > Y_LIMIT;
        return outside ? POSITIONED : POSITIONED | x + X_ORIGIN | y + Y_ORIGIN << Y_SHIFT;
    }
}
