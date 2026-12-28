package net.auramc.mod.wardrobe;

import net.auramc.mod.protocol.PacketReader;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Arrays;

final class BonePoses {

    private static final int STRIDE = 7;
    private static final int OFFSET_COMPONENTS = 3;

    private final float[] values;

    private BonePoses(float[] values) {
        this.values = values;
    }

    static BonePoses read(PacketReader in) {
        float[] values = new float[in.readCount()];
        for (int i = 0; i < values.length; i++) {
            values[i] = in.readFloat();
        }
        return new BonePoses(values);
    }

    int count() {
        return values.length / STRIDE;
    }

    Vector3f offset(int bone) {
        int start = bone * STRIDE;
        return new Vector3f(values[start], values[start + 1], values[start + 2]);
    }

    Quaternionf rotation(int bone) {
        int start = bone * STRIDE + OFFSET_COMPONENTS;
        return new Quaternionf(values[start], values[start + 1], values[start + 2], values[start + 3]);
    }

    BonePoses blend(BonePoses target, float amount) {
        if (this == target || values.length != target.values.length) {
            return target;
        }
        float[] blended = Arrays.copyOf(values, values.length);
        for (int bone = 0; bone < count(); bone++) {
            int start = bone * STRIDE;
            for (int i = start; i < start + OFFSET_COMPONENTS; i++) {
                blended[i] += (target.values[i] - blended[i]) * amount;
            }
            Quaternionf rotation = rotation(bone).slerp(target.rotation(bone), amount);
            blended[start + 3] = rotation.x;
            blended[start + 4] = rotation.y;
            blended[start + 5] = rotation.z;
            blended[start + 6] = rotation.w;
        }
        return new BonePoses(blended);
    }
}
