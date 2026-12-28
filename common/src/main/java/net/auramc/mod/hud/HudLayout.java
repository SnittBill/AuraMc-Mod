package net.auramc.mod.hud;

import net.auramc.mod.AuraMc;
import net.auramc.mod.io.JsonFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class HudLayout {

    static final double MIN_SIZE = 0.5;
    static final double MAX_SIZE = 3;

    private static final String FILE_NAME = "huds.json";

    private final JsonFile<SavedLayout> file;
    private final Map<HudId, HudElement> elements = new EnumMap<>(HudId.class);
    private SavedLayout saved = new SavedLayout();

    public HudLayout(Path directory) {
        file = new JsonFile<>(directory.resolve(FILE_NAME), SavedLayout.class);
    }

    public void load() {
        try {
            file.read().filter(SavedLayout::isComplete).ifPresent(layout -> {
                layout.places.values().removeIf(placement -> placement == null || !placement.isValid());
                saved = layout;
            });
        } catch (IOException e) {
            AuraMc.LOGGER.warn("HUD layout is not readable, using defaults", e);
        }
    }

    void save() {
        try {
            file.write(saved);
        } catch (IOException e) {
            AuraMc.LOGGER.warn("HUD layout is not saved", e);
        }
    }

    public boolean isMoved(HudId id, int slot) {
        HudPlacement placement = saved.places.get(id.key());
        return placement != null && placement.slot == slot;
    }

    public HudElement place(HudId id, int slot, HudBounds bounds) {
        HudElement element = elements.computeIfAbsent(id, HudElement::new);
        element.update(bounds, slot, isMoved(id, slot) ? saved.places.get(id.key()) : null);
        return element;
    }

    List<HudElement> visibleElements() {
        return elements.values().stream().filter(HudElement::isVisible).toList();
    }

    void move(HudElement element, double x, double y, double size) {
        HudBounds bounds = element.bounds();
        HudPlacement placement = new HudPlacement();
        placement.size = Math.clamp(size, MIN_SIZE, MAX_SIZE);
        placement.slot = element.slot();
        placement.x = fraction(x, bounds.freeWidth(placement.size));
        placement.y = fraction(y, bounds.freeHeight(placement.size));
        saved.places.put(element.id().key(), placement);
        element.update(bounds, element.slot(), placement);
    }

    private static double fraction(double position, double free) {
        return free <= 0 ? 0 : Math.clamp(position / free, 0.0, 1.0);
    }

    void reset(HudId id) {
        saved.places.remove(id.key());
    }

    void resetAll() {
        saved.places.clear();
    }

    private static final class SavedLayout {

        private Map<String, HudPlacement> places = new TreeMap<>();

        private boolean isComplete() {
            return places != null;
        }
    }
}
