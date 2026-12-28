package net.auramc.mod.title;

import net.auramc.mod.update.ModUpdater;

final class UpdateRow {

    private final ModUpdater updater;
    private final TitleActions actions;

    UpdateRow(ModUpdater updater, TitleActions actions) {
        this.updater = updater;
        this.actions = actions;
    }

    void press() {
        switch (updater.status()) {
            case AVAILABLE, FAILED -> updater.download();
            case READY -> actions.quit();
            default -> {
            }
        }
    }

    void draw(TitleWidgets widgets, double y) {
        double progress = updater.progress();
        switch (updater.status()) {
            case AVAILABLE -> draw(widgets, "ОБНОВИТЬ МОД", updater.newVersion(), 0, y);
            case DOWNLOADING -> draw(widgets, "СКАЧИВАЮ", (int) (progress * 100) + "%", progress, y);
            case READY -> draw(widgets, "ПЕРЕЗАПУСТИ ИГРУ", "", 0, y);
            case FAILED -> draw(widgets, "НЕ СКАЧАЛОСЬ", "ЕЩЁ РАЗ", 0, y);
            case NONE -> {
            }
        }
    }

    private static void draw(TitleWidgets widgets, String name, String value, double progress, double y) {
        widgets.highlightedRow(TitleButton.UPDATE, name, value, progress, y);
    }
}
