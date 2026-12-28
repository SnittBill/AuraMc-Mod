package net.auramc.mod.wardrobe;

public enum WearerMotion {

    IDLE("idle"),
    WALK("walk"),
    HOVER("hover"),
    FLY("fly");

    private final String clipName;

    WearerMotion(String clipName) {
        this.clipName = clipName;
    }

    String clipName() {
        return clipName;
    }

    public static WearerMotion of(boolean moving, boolean flying, boolean gliding) {
        if (gliding) {
            return FLY;
        }
        if (flying) {
            return moving ? FLY : HOVER;
        }
        return moving ? WALK : IDLE;
    }
}
