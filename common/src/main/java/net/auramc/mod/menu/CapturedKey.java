package net.auramc.mod.menu;

public record CapturedKey(int code, String name, String conflict) {

    public static final CapturedKey CANCELLED = new CapturedKey(-1, "", "");
    public static final CapturedKey REMOVED = new CapturedKey(0, "", "");
}
