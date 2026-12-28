package net.auramc.mod.wardrobe;

import net.auramc.mod.protocol.PacketReader;

import java.util.List;

record WearableClip(String name, boolean looped, List<BonePoses> frames) {

    static WearableClip read(PacketReader in) {
        return new WearableClip(in.readString(), in.readBoolean(), in.readList(BonePoses::read));
    }

    BonePoses at(float ticks) {
        int frame = (int) ticks;
        return frame(frame).blend(frame(frame + 1), ticks - frame);
    }

    private BonePoses frame(int index) {
        return frames.get(looped ? index % frames.size() : Math.min(index, frames.size() - 1));
    }
}
