package net.auramc.mod.input;

public enum MenuKey {

    UP(0),
    DOWN(1),
    LEFT(2),
    RIGHT(3),
    JUMP(4),
    SNEAK(5),
    DIGIT_1(10),
    DIGIT_2(11),
    DIGIT_3(12),
    DIGIT_4(13),
    DIGIT_5(14);

    private final int code;

    MenuKey(int code) {
        this.code = code;
    }

    public int code() {
        return code;
    }

    public boolean isDirection() {
        return code <= RIGHT.code;
    }

    public static MenuKey digit(int digit) {
        return values()[DIGIT_1.ordinal() + digit - 1];
    }
}
