package net.auramc.mod.input;

import net.auramc.mod.platform.ServerConnection;
import net.auramc.mod.protocol.ClientMessage;
import net.auramc.mod.protocol.PacketReader;
import net.auramc.mod.protocol.PacketWriter;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class AbilityKeys {

    private final ServerConnection connection;
    private Set<Integer> boundKeys = Set.of();
    private List<String> slotLabels = List.of();
    private int heldKey = KeyCodes.NONE;

    public AbilityKeys(ServerConnection connection) {
        this.connection = connection;
    }

    public void read(PacketReader in) {
        boundKeys = Set.copyOf(in.readList(PacketReader::readVarInt));
        slotLabels = in.hasRemaining() ? in.readList(AbilityKeys::readLabel) : List.of();
    }

    private static String readLabel(PacketReader in) {
        int code = in.readVarInt();
        String name = in.readString();
        return code == KeyCodes.NONE ? null : KeyCodes.shortLabel(code, name);
    }

    public void clear() {
        boundKeys = Set.of();
        slotLabels = List.of();
    }

    public boolean isBound(int code) {
        return boundKeys.contains(code);
    }

    public List<String> labels(List<Integer> slots) {
        List<String> labels = new ArrayList<>(slots.size());
        for (int slot : slots) {
            labels.add(slot >= 0 && slot < slotLabels.size() ? slotLabels.get(slot) : null);
        }
        return labels;
    }

    public boolean press(int code) {
        if (!isBound(code)) {
            return false;
        }
        if (code != heldKey) {
            connection.send(new PacketWriter(ClientMessage.HOTKEY).writeVarInt(code));
        }
        heldKey = code;
        return true;
    }

    public void release(int code) {
        if (code == heldKey) {
            heldKey = KeyCodes.NONE;
        }
    }
}
