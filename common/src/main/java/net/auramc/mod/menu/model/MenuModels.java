package net.auramc.mod.menu.model;

import net.auramc.mod.protocol.PacketReader;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class MenuModels {

    private List<MenuModel> models = List.of();
    private List<ModelPanel> panels = List.of();

    public void read(PacketReader in) {
        panels = in.readList(ModelPanel::read);
        Map<String, MenuModel> previous = models.stream()
                .collect(Collectors.toMap(MenuModel::key, Function.identity(), (first, second) -> second));
        List<MenuModel> next = in.readList(MenuModel::read);
        next.forEach(model -> model.continueFrom(previous.get(model.key())));
        models = next;
    }

    public void clear() {
        models = List.of();
        panels = List.of();
    }

    public void rotateAt(float x, float y, float dx) {
        if (dx != 0) {
            models.forEach(model -> model.rotateIfUnder(x, y, dx));
        }
    }

    public List<MenuModel> models() {
        return models;
    }

    public List<ModelPanel> panels() {
        return panels;
    }
}
