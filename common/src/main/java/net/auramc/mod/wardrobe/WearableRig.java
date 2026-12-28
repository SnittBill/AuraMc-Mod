package net.auramc.mod.wardrobe;

import net.auramc.mod.protocol.PacketReader;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class WearableRig {

    private final String model;
    private final String namespace;
    private final List<Bone> bones;
    private final Map<String, WearableClip> clips;
    private Object renderable;

    private WearableRig(PacketReader in) {
        model = in.readString();
        namespace = in.readString();
        bones = in.readList(Bone::read);
        clips = in.readList(WearableClip::read).stream()
                .filter(clip -> !clip.frames().isEmpty())
                .collect(Collectors.toMap(WearableClip::name, Function.identity(), (first, second) -> second));
    }

    static WearableRig read(PacketReader in) {
        return new WearableRig(in);
    }

    public String namespace() {
        return namespace;
    }

    public String model() {
        return model;
    }

    public List<Bone> bones() {
        return bones;
    }

    boolean isAnimated() {
        return !clips.isEmpty();
    }

    WearableClip clip(WearerMotion motion) {
        WearableClip clip = clips.getOrDefault(motion.clipName(), clips.get(WearerMotion.IDLE.clipName()));
        return clip != null ? clip : clips.values().iterator().next();
    }

    public Object renderable() {
        return renderable;
    }

    public void setRenderable(Object value) {
        renderable = value;
    }

    public record Bone(String name, float scale) {

        private static Bone read(PacketReader in) {
            return new Bone(in.readString(), in.readFloat());
        }
    }
}
