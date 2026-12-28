package net.auramc.mod.pack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

final class PackSettings {

    private PackVariant variant = PackVariant.SOLID;
    private PackVariant kind = PackVariant.SOLID;
    private int starts;
    private PackVariant server;
    private Map<String, List<PackPart>> sets = new TreeMap<>();
    private List<PackPart> last = List.of();

    boolean isComplete() {
        return variant != null && sets != null && last != null;
    }

    void beginLaunch() {
        starts++;
        if (variant != PackVariant.OFF) {
            kind = variant;
        } else if (kind != PackVariant.FLAT) {
            kind = PackVariant.SOLID;
        }
    }

    PackVariant variant() {
        return variant;
    }

    PackVariant kind() {
        return kind;
    }

    boolean isEnabled() {
        return variant != PackVariant.OFF;
    }

    void choose(PackVariant chosen) {
        variant = chosen;
        if (isEnabled()) {
            kind = chosen;
        }
    }

    int launches() {
        return starts;
    }

    PackVariant serverVariant() {
        return server;
    }

    void setServerVariant(PackVariant value) {
        server = value;
    }

    List<PackPart> lastLoaded() {
        return last;
    }

    void setLastLoaded(List<PackPart> parts) {
        last = parts;
    }

    Map<String, List<PackPart>> sets() {
        return sets;
    }

    void setSets(Map<String, List<PackPart>> value) {
        sets = value;
    }

    List<PackPart> set(String key) {
        return sets.getOrDefault(key, List.of());
    }

    List<PackPart> selectedParts() {
        if (!isEnabled()) {
            return List.of();
        }
        return Stream.concat(set(ServerPacks.LOBBY).stream(), set(variant.key()).stream()).toList();
    }

    void rememberPart(String setKey, PackPart part) {
        List<PackPart> parts = new ArrayList<>(set(setKey));
        parts.removeIf(known -> !known.family().equals(part.family()));
        int index = parts.stream().map(PackPart::id).toList().indexOf(part.id());
        if (index < 0) {
            parts.add(part);
        } else {
            parts.set(index, part);
        }
        sets.put(setKey, parts);
    }
}
