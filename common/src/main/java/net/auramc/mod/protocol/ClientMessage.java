package net.auramc.mod.protocol;

public enum ClientMessage {

    HELLO(0),
    POINTER(1),
    CLICK(2),
    WHEEL(3),
    KEY(4),
    CLOSE(5),
    BIND_KEY(6),
    HOTKEY(7),
    TEXT(8),
    MAP_VIEW(10),
    HUD_LAYOUT(11),
    DOLL_ROTATION(12);

    private final int id;

    ClientMessage(int id) {
        this.id = id;
    }

    int id() {
        return id;
    }
}
