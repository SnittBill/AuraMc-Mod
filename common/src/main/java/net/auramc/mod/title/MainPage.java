package net.auramc.mod.title;

import net.auramc.mod.Endpoints;
import net.auramc.mod.pack.PackManager;

final class MainPage implements TitlePage {

    private final TitleActions actions;
    private final PackManager packs;
    private final UpdateRow updateRow;
    private final Runnable openAddressPage;
    private final Runnable openPackPage;
    private final JoinButton playButton;

    MainPage(TitleActions actions, PackManager packs, UpdateRow updateRow, Runnable openAddressPage,
             Runnable openPackPage) {
        this.actions = actions;
        this.packs = packs;
        this.updateRow = updateRow;
        this.openAddressPage = openAddressPage;
        this.openPackPage = openPackPage;
        playButton = new JoinButton(TitleButton.PLAY, "ИГРАТЬ", packs, () -> actions.join(Endpoints.SERVER));
    }

    @Override
    public void press(TitleButton button) {
        switch (button) {
            case PLAY -> playButton.press();
            case ADDRESS -> {
                playButton.cancel();
                openAddressPage.run();
            }
            case PACK -> {
                playButton.cancel();
                openPackPage.run();
            }
            case OPTIONS -> actions.openOptions();
            case QUIT -> actions.quit();
            case UPDATE -> updateRow.press();
            default -> {
            }
        }
    }

    @Override
    public void tick() {
        playButton.tick();
    }

    @Override
    public void close() {
        playButton.cancel();
    }

    @Override
    public void draw(TitleWidgets widgets) {
        TitleFrame frame = widgets.frame();
        double y = playButton.draw(widgets, true, frame.top() + frame.units(TitleStyle.TOP));
        y = widgets.row(TitleButton.ADDRESS, "ВОЙТИ ПО IP", TitleWidgets.RowValue.NONE, y);
        String packTitle = packs.isEnabled() ? packs.kind().title() : "ВЫКЛ";
        y = widgets.row(TitleButton.PACK, "РЕСУРСПАК",
                TitleWidgets.RowValue.toggled(packTitle, packs.isEnabled()), y);
        y = widgets.row(TitleButton.OPTIONS, "НАСТРОЙКИ", TitleWidgets.RowValue.NONE, y);
        y = widgets.row(TitleButton.QUIT, "ВЫХОД", TitleWidgets.RowValue.NONE, y);
        updateRow.draw(widgets, y);
    }
}
