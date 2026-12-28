package net.auramc.mod.input;

import java.util.Locale;
import java.util.Map;

public final class KeyCodes {

    public static final int NONE = 0;
    public static final int UNKNOWN = -1;

    private static final int MOUSE_OFFSET = 1000;
    private static final int F1 = 290;
    private static final int F25 = 314;
    private static final int KEYPAD_0 = 320;
    private static final int KEYPAD_9 = 329;
    private static final int MAX_LABEL_LENGTH = 3;
    private static final String UNKNOWN_LABEL = "?";

    private static final Map<Integer, String> LABELS = Map.ofEntries(
            Map.entry(32, "SPC"),
            Map.entry(257, "ENT"),
            Map.entry(258, "TAB"),
            Map.entry(260, "INS"),
            Map.entry(261, "DEL"),
            Map.entry(262, "→"),
            Map.entry(263, "←"),
            Map.entry(264, "↓"),
            Map.entry(265, "↑"),
            Map.entry(266, "PU"),
            Map.entry(267, "PD"),
            Map.entry(268, "HM"),
            Map.entry(269, "END"),
            Map.entry(280, "CAP"),
            Map.entry(281, "SL"),
            Map.entry(282, "NL"),
            Map.entry(283, "PS"),
            Map.entry(284, "PB"),
            Map.entry(330, "N."),
            Map.entry(331, "N/"),
            Map.entry(332, "N*"),
            Map.entry(333, "N-"),
            Map.entry(334, "N+"),
            Map.entry(335, "NE"),
            Map.entry(340, "LS"),
            Map.entry(341, "LC"),
            Map.entry(342, "LA"),
            Map.entry(343, "LW"),
            Map.entry(344, "RS"),
            Map.entry(345, "RC"),
            Map.entry(346, "RA"),
            Map.entry(347, "RW"),
            Map.entry(348, "MN"));

    private KeyCodes() {
    }

    public static int ofMouseButton(int button) {
        return MOUSE_OFFSET + button;
    }

    static String shortLabel(int code, String name) {
        if (code >= MOUSE_OFFSET) {
            return "M" + (code - MOUSE_OFFSET + 1);
        }
        if (code >= F1 && code <= F25) {
            return "F" + (code - F1 + 1);
        }
        if (code >= KEYPAD_0 && code <= KEYPAD_9) {
            return "N" + (code - KEYPAD_0);
        }
        String label = LABELS.get(code);
        return label != null ? label : shorten(name);
    }

    private static String shorten(String name) {
        String upperCase = name.trim().toUpperCase(Locale.ROOT);
        if (upperCase.isEmpty()) {
            return UNKNOWN_LABEL;
        }
        return upperCase.length() > MAX_LABEL_LENGTH ? upperCase.substring(0, MAX_LABEL_LENGTH) : upperCase;
    }
}
