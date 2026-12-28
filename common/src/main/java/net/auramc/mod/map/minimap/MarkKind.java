package net.auramc.mod.map.minimap;

import java.util.Arrays;
import java.util.Optional;

enum MarkKind {

    MOB('M', 2),
    BOSS('B', 2),
    WAYPOINT('W', 2),
    PLAYER('P', 2),
    TARGET('T', 9);

    private final char code;
    private final double margin;

    MarkKind(char code, double margin) {
        this.code = code;
        this.margin = margin;
    }

    static Optional<MarkKind> byCode(int code) {
        return Arrays.stream(values()).filter(kind -> kind.code == code).findFirst();
    }

    double margin() {
        return margin;
    }
}
