package net.auramc.mod.fabric.render.model;

import net.auramc.mod.menu.model.MenuModel;

import java.util.Optional;

@FunctionalInterface
interface ModelSource {

    ModelSource UNAVAILABLE = (model, angle) -> Optional.empty();

    Optional<RenderedModel> extract(MenuModel model, float angle);
}
