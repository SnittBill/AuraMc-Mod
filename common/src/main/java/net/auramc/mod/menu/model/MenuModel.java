package net.auramc.mod.menu.model;

import net.auramc.mod.protocol.PacketReader;

public final class MenuModel {

    private static final double TALL_REACH = 320;
    private static final double TALL_CENTER_OFFSET = 260;
    private static final double MIN_REACH = 80;
    private static final double REACH_PER_SIZE = 0.75;

    private final String key;
    private final ModelKind kind;
    private final ModelMotion motion;
    private final float centerX;
    private final float centerY;
    private final float size;
    private final String slot;
    private final ModelPose pose;
    private final ModelItem item;

    private ModelRotation rotation = new ModelRotation();
    private Object renderable;

    private MenuModel(PacketReader in) {
        key = in.readString();
        kind = ModelKind.byId(in.readUnsignedByte());
        motion = ModelMotion.byId(in.readUnsignedByte());
        centerX = in.readFloat();
        centerY = in.readFloat();
        size = in.readFloat();
        slot = in.readString();
        pose = kind.isItem() ? ModelPose.read(in) : ModelPose.IDENTITY;
        item = ModelItem.read(in);
    }

    static MenuModel read(PacketReader in) {
        return new MenuModel(in);
    }

    void continueFrom(MenuModel previous) {
        if (previous == null || previous.kind != kind) {
            return;
        }
        rotation = previous.rotation;
        if (previous.item.equals(item) && previous.slot.equals(slot)) {
            renderable = previous.renderable;
        }
    }

    void rotateIfUnder(float x, float y, float dx) {
        if (motion != ModelMotion.STILL && isUnder(x, y)) {
            rotation.drag(dx);
        }
    }

    private boolean isUnder(float x, float y) {
        boolean tall = motion == ModelMotion.SLOW_SPIN && kind == ModelKind.PLAIN_ITEM;
        double reach = tall ? TALL_REACH : Math.max(MIN_REACH, size * REACH_PER_SIZE);
        double middleY = tall ? centerY - TALL_CENTER_OFFSET : centerY;
        return Math.abs(x - centerX) <= reach && Math.abs(y - middleY) <= reach;
    }

    public String key() {
        return key;
    }

    public ModelKind kind() {
        return kind;
    }

    public float centerX() {
        return centerX;
    }

    public float centerY() {
        return centerY;
    }

    public float size() {
        return size;
    }

    public String slot() {
        return slot;
    }

    public ModelPose pose() {
        return pose;
    }

    public ModelItem item() {
        return item;
    }

    public float angle(long now) {
        return rotation.angle(motion, now);
    }

    public Object renderable() {
        return renderable;
    }

    public void setRenderable(Object value) {
        renderable = value;
    }
}
