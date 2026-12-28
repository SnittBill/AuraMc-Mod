package net.auramc.mod.wardrobe;

import net.auramc.mod.protocol.PacketReader;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Wardrobe {

    private final Map<String, WearableRig> rigs = new HashMap<>();
    private final Map<Integer, Map<String, WornItem>> wornItems = new HashMap<>();

    public void readRig(PacketReader in) {
        WearableRig rig = WearableRig.read(new PacketReader(in.readDeflated()));
        rigs.put(rig.model(), rig);
    }

    public void readWornItem(PacketReader in) {
        int entityId = in.readVarInt();
        String slot = in.readString();
        String model = in.readString();
        boolean glowing = in.readBoolean();
        float backOffset = in.readFloat();
        if (model.isEmpty()) {
            takeOff(entityId, slot);
            return;
        }
        wornItems.computeIfAbsent(entityId, id -> new LinkedHashMap<>())
                .computeIfAbsent(slot, name -> new WornItem(WearableAnchor.ofSlot(name)))
                .update(model, glowing, backOffset);
    }

    private void takeOff(int entityId, String slot) {
        wornItems.computeIfPresent(entityId, (id, items) -> {
            items.remove(slot);
            return items.isEmpty() ? null : items;
        });
    }

    public void clear() {
        rigs.clear();
        wornItems.clear();
    }

    public boolean isWearing(int entityId) {
        return wornItems.containsKey(entityId);
    }

    public void render(Wearer wearer, BoneRenderer renderer) {
        for (WornItem item : wornItems.getOrDefault(wearer.entityId(), Map.of()).values()) {
            WearableRig rig = rigs.get(item.model());
            if (rig != null && rig.isAnimated()) {
                item.render(wearer, rig, renderer);
            }
        }
    }
}
