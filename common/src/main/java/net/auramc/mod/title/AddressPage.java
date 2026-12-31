package net.auramc.mod.title;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.pack.PackManager;

import java.util.Arrays;
import java.util.Optional;

final class AddressPage implements TitlePage {

    private static final double ADDRESS_SIZE = 3;
    private static final double REGION_SIZE = 2;

    private final TitleActions actions;
    private final AddressHistory history;
    private final Runnable goBack;
    private final AddressField field = new AddressField();
    private final AddressFieldView fieldView = new AddressFieldView(field);
    private final JoinButton joinButton;
    private String requested = "";

    AddressPage(TitleActions actions, PackManager packs, AddressHistory history, Runnable goBack) {
        this.actions = actions;
        this.history = history;
        this.goBack = goBack;
        joinButton = new JoinButton(TitleButton.JOIN, "ВОЙТИ", packs, this::join);
        field.replace(history.last());
        field.selectAll();
    }

    private void join() {
        history.remember(requested);
        actions.join(requested);
    }

    private boolean canJoin() {
        return actions.isValidAddress(field.text());
    }

    @Override
    public Optional<AddressField> textInput() {
        return Optional.of(field);
    }

    @Override
    public Optional<TitleButton> defaultButton() {
        return Optional.of(TitleButton.JOIN);
    }

    @Override
    public void press(TitleButton button) {
        switch (button) {
            case JOIN -> {
                if (canJoin()) {
                    requested = field.text();
                    joinButton.press();
                }
            }
            case BACK -> {
                joinButton.cancel();
                goBack.run();
            }
            default -> Arrays.stream(NetworkAddress.values())
                    .filter(known -> known.button() == button)
                    .findFirst()
                    .ifPresent(known -> field.replace(known.address()));
        }
    }

    @Override
    public void tick() {
        if (!field.text().equals(requested)) {
            joinButton.cancel();
        }
        joinButton.tick();
    }

    @Override
    public void close() {
        joinButton.cancel();
    }

    @Override
    public void draw(TitleWidgets widgets) {
        TitleFrame frame = widgets.frame();
        double y = fieldView.draw(widgets, frame.top() + frame.units(TitleStyle.TOP));
        for (NetworkAddress known : NetworkAddress.values()) {
            y = drawKnownAddress(widgets, known, y);
        }
        y = joinButton.draw(widgets, canJoin(), y);
        widgets.row(TitleButton.BACK, "НАЗАД", TitleWidgets.RowValue.NONE, y);
    }

    private double drawKnownAddress(TitleWidgets widgets, NetworkAddress known, double y) {
        TitleFrame frame = widgets.frame();
        Painter painter = frame.painter();
        Area area = widgets.rowArea(y);
        double glow = widgets.place(known.button(), area);
        boolean selected = known.address().equals(field.text());
        int line = selected ? TitleStyle.GOLD : Colors.mix(TitleStyle.LINE_DIM, TitleStyle.LINE_HOVERED, glow);
        widgets.plate(area, Colors.mix(TitleStyle.CARD, TitleStyle.PANEL_HOVERED, glow), line);
        double size = frame.wholeUnits(ADDRESS_SIZE);
        double regionSize = frame.wholeUnits(REGION_SIZE);
        painter.text(known.address(), widgets.rowTextX(area, glow), TitleWidgets.centeredTextY(area, size), size,
                TitleStyle.TEXT);
        painter.text(known.region(), widgets.rowValueX(area, known.region(), regionSize),
                TitleWidgets.centeredTextY(area, regionSize), regionSize,
                selected ? TitleStyle.GOLD : TitleStyle.TEXT_MUTED);
        return widgets.nextY(area);
    }
}
