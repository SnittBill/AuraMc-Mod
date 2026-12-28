package net.auramc.mod.menu.model;

public enum ModelKind {

    GUI_ITEM,
    PLAIN_ITEM,
    BACKGROUND_ITEM,
    ARMOR,
    PLAYER,
    VIEWER;

    private static final ModelKind[] VALUES = values();

    static ModelKind byId(int id) {
        if (id >= VALUES.length) {
            throw new IllegalArgumentException("Unknown model kind: " + id);
        }
        return VALUES[id];
    }

    public boolean isItem() {
        return this == GUI_ITEM || this == PLAIN_ITEM || this == BACKGROUND_ITEM;
    }
}
