package net.auramc.mod.menu.model;

import net.auramc.mod.protocol.PacketReader;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record ModelPose(Vector3f offset, Quaternionf rotation, float scale) {

    static final ModelPose IDENTITY = new ModelPose(new Vector3f(), new Quaternionf(), 1);

    static ModelPose read(PacketReader in) {
        Vector3f offset = new Vector3f(in.readFloat(), in.readFloat(), in.readFloat());
        Quaternionf rotation = new Quaternionf(in.readFloat(), in.readFloat(), in.readFloat(), in.readFloat());
        return new ModelPose(offset, rotation, in.readFloat());
    }
}
