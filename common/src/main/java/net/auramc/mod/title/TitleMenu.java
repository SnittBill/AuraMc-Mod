package net.auramc.mod.title;

import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.draw.TextureArea;
import net.auramc.mod.pack.PackManager;
import net.auramc.mod.platform.Textures;
import net.auramc.mod.update.ModUpdater;

import java.util.Optional;

public final class TitleMenu {

    private static final double LOGO_WIDTH = 246;
    private static final double LOGO_HEIGHT = 58;
    private static final double LOGO_BOTTOM_OFFSET = 72;
    private static final double LOGO_FADE_SECONDS = 0.4;
    private static final double VERSION_BOTTOM_OFFSET = 44;
    private static final double MAX_STEP_SECONDS = 0.1;
    private static final double NANOS_PER_SECOND = 1e9;

    private final TitleActions actions;
    private final TitlePictures pictures;
    private final String version;
    private final TitleButtons buttons = new TitleButtons();
    private final TitleBackground background;
    private final MainPage mainPage;
    private final AddressPage addressPage;
    private final PackPage packPage;
    private TitlePage page;
    private TitlePicture logo;
    private double drawnAt;

    public TitleMenu(TitleActions actions, TitlePictures pictures, Textures textures, PackManager packs,
                     ModUpdater updater, AddressHistory addresses, String version) {
        this.actions = actions;
        this.pictures = pictures;
        this.version = version;
        background = new TitleBackground(pictures, textures, packs.launches());
        mainPage = new MainPage(actions, packs, new UpdateRow(updater, actions), this::openAddressPage,
                this::openPackPage);
        addressPage = new AddressPage(actions, packs, addresses, this::openMainPage);
        packPage = new PackPage(actions, packs, pictures, this::openMainPage);
        page = mainPage;
    }

    private void openAddressPage() {
        open(addressPage);
    }

    private void openPackPage() {
        open(packPage);
    }

    private void openMainPage() {
        open(mainPage);
    }

    private void open(TitlePage opened) {
        page = opened;
        buttons.reset();
    }

    public void movePointer(double x, double y) {
        buttons.movePointer(x, y);
    }

    public void press() {
        buttons.active().ifPresent(this::press);
    }

    public void submit() {
        buttons.focused().or(page::defaultButton).or(buttons::active).ifPresent(this::press);
    }

    private void press(TitleButton button) {
        actions.playClickSound();
        page.press(button);
    }

    public Optional<AddressField> textInput() {
        return page.textInput();
    }

    public void moveFocus(int direction) {
        buttons.moveFocus(direction);
    }

    public void goBack() {
        if (page != mainPage) {
            page.press(TitleButton.BACK);
        }
    }

    public void tick() {
        page.tick();
    }

    public void draw(Painter painter) {
        double time = System.nanoTime() / NANOS_PER_SECOND;
        double step = drawnAt == 0 ? 0 : Math.min(MAX_STEP_SECONDS, time - drawnAt);
        drawnAt = time;
        TitleFrame frame = new TitleFrame(painter, time, step);
        background.draw(frame, buttons.pointerX(), buttons.pointerY());
        drawLogo(frame);
        buttons.beginFrame();
        page.draw(new TitleWidgets(frame, buttons));
        painter.text(version, frame.units(TitleStyle.LEFT), painter.height() - frame.units(VERSION_BOTTOM_OFFSET),
                frame.wholeUnits(2), TitleStyle.TEXT_MUTED);
    }

    private void drawLogo(TitleFrame frame) {
        if (logo == null) {
            logo = new TitlePicture(pictures.load("logo", false));
        }
        if (logo.isShown(frame.time())) {
            double scale = frame.wholeUnits(2);
            double height = LOGO_HEIGHT * scale;
            double bottom = frame.top() + frame.units(TitleStyle.TOP - LOGO_BOTTOM_OFFSET);
            frame.painter().image(logo.texture(), frame.units(TitleStyle.LEFT - 8), bottom - height, LOGO_WIDTH * scale,
                    height, TextureArea.FULL, Colors.whiteWithOpacity(logo.age(frame.time()) / LOGO_FADE_SECONDS));
        }
    }

    public void close() {
        background.close();
        mainPage.close();
        addressPage.close();
        packPage.close();
        if (logo != null) {
            logo.close();
            logo = null;
        }
    }
}
