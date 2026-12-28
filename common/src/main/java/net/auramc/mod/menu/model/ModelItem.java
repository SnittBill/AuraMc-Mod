package net.auramc.mod.menu.model;

import net.auramc.mod.protocol.PacketReader;

import java.util.List;
import java.util.OptionalInt;

public record ModelItem(String id, String model, List<Float> floats, List<Boolean> flags, List<String> strings,
                        List<Integer> colors, OptionalInt dye, boolean glint, String wornAsset, String skin) {

    static ModelItem read(PacketReader in) {
        return new ModelItem(in.readString(), in.readString(), in.readList(PacketReader::readFloat),
                in.readList(PacketReader::readBoolean), in.readList(PacketReader::readString),
                in.readList(PacketReader::readVarInt), readDye(in), in.readBoolean(), in.readString(), in.readString());
    }

    private static OptionalInt readDye(PacketReader in) {
        int dye = in.readVarInt();
        return dye == 0 ? OptionalInt.empty() : OptionalInt.of(dye - 1);
    }

    public boolean hasCustomModelData() {
        return !floats.isEmpty() || !flags.isEmpty() || !strings.isEmpty() || !colors.isEmpty();
    }
}
