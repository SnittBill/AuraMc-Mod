package net.auramc.mod.menu;

import net.auramc.mod.draw.Canvas;
import net.auramc.mod.frame.Frame;
import net.auramc.mod.input.MenuKey;
import net.auramc.mod.map.planet.PlanetMap;
import net.auramc.mod.menu.model.MenuModels;
import net.auramc.mod.platform.ServerConnection;
import net.auramc.mod.protocol.ClientMessage;
import net.auramc.mod.protocol.PacketReader;
import net.auramc.mod.protocol.PacketWriter;

import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class Menu {

    private static final int LEFT_BUTTON = 0;
    private static final double DRAG_THRESHOLD = 8;
    private static final long POINTER_INTERVAL_MS = 45;

    private final ServerConnection connection;
    private final MenuContent content = new MenuContent();
    private final MenuModels models = new MenuModels();
    private final FittingDoll doll = new FittingDoll();
    private final HoverHint hint = new HoverHint();

    private boolean open;
    private boolean capturingKey;
    private TextField textField;
    private PlanetMap map;

    private float pointerX = (float) Canvas.CENTER_X;
    private float pointerY = (float) Canvas.CENTER_Y;
    private float sentX = Float.NaN;
    private float sentY = Float.NaN;
    private long sentAt;
    private String hovered;

    private String pressedMarker;
    private float pressX;
    private float pressY;

    public Menu(ServerConnection connection) {
        this.connection = connection;
    }

    public void open() {
        reset();
        open = true;
    }

    public void reset() {
        open = false;
        content.clear();
        models.clear();
        map = null;
        pressedMarker = null;
        capturingKey = false;
        textField = null;
        doll.clear();
        hovered = null;
        hint.clear();
        sentX = Float.NaN;
        sentY = Float.NaN;
    }

    public void showScene(Frame frame, List<Zone> zones) {
        content.showScene(frame, zones);
        refreshHover();
    }

    public void showOverlay(Frame frame, List<Zone> zones, boolean modal) {
        content.showOverlay(frame, zones, modal);
        refreshHover();
    }

    public void refreshHover() {
        hint.clear();
        hovered = targetAt(pointerX, pointerY);
    }

    public void showMap(PlanetMap planetMap) {
        map = planetMap;
    }

    public void readTextField(PacketReader in) {
        boolean visible = in.readBoolean();
        TextField field = TextField.read(in);
        textField = visible ? field : null;
    }

    public void readKeyCapture(PacketReader in) {
        capturingKey = in.hasRemaining() && in.readBoolean();
    }

    public void readDoll(PacketReader in) {
        doll.read(in);
    }

    public static List<Zone> readZones(PacketReader in) {
        return in.readList(Zone::read);
    }

    public boolean isOpen() {
        return open;
    }

    public Frame scene() {
        return content.scene();
    }

    public Frame overlay() {
        return content.overlay();
    }

    public MenuModels models() {
        return models;
    }

    public FittingDoll doll() {
        return doll;
    }

    public PlanetMap map() {
        return map;
    }

    public TextField textField() {
        return textField;
    }

    public boolean isCapturingKey() {
        return capturingKey;
    }

    public Zone hint() {
        return capturingKey ? null : hint.current();
    }

    public Zone zoneUnderPointer() {
        return content.zoneAt(pointerX, pointerY);
    }

    public void movePointer(float x, float y) {
        float dx = x - pointerX;
        models.rotateAt(x, y, dx);
        if (doll.isHeld()) {
            doll.drag(dx);
        }
        pointerX = x;
        pointerY = y;
        if (!open || doll.isHeld()) {
            return;
        }
        Zone zone = zoneUnderPointer();
        if (movePointerOnMap(zone)) {
            return;
        }
        String target = zone == null ? null : zone.id();
        if (!Objects.equals(target, hovered)) {
            hovered = target;
            hint.show(zone);
            sendPointer();
        }
    }

    private boolean movePointerOnMap(Zone zone) {
        if (map == null) {
            return false;
        }
        if (pressedMarker != null && Math.hypot(pointerX - pressX, pointerY - pressY) > DRAG_THRESHOLD) {
            pressedMarker = null;
            map.grab();
        }
        map.movePointer(pointerX, pointerY, zone != null || content.isModal());
        return map.isDragged();
    }

    public void tick() {
        boolean moved = !(Math.abs(pointerX - sentX) < 1 && Math.abs(pointerY - sentY) < 1);
        if (open && moved && System.currentTimeMillis() - sentAt >= POINTER_INTERVAL_MS) {
            sendPointer();
        }
    }

    public void press(int button) {
        if (button == LEFT_BUTTON && isPointerOnDoll()) {
            doll.grab();
            return;
        }
        if (button != LEFT_BUTTON || !isPointerOnMap()) {
            click(button);
            return;
        }
        pressedMarker = map.markerAt(pointerX, pointerY);
        pressX = pointerX;
        pressY = pointerY;
        if (pressedMarker == null) {
            map.grab();
        }
    }

    public void release(int button) {
        if (button != LEFT_BUTTON) {
            return;
        }
        if (doll.isHeld()) {
            doll.release();
            sendDollRotation();
        }
        if (map != null) {
            map.release();
        }
        if (pressedMarker != null) {
            pressedMarker = null;
            click(LEFT_BUTTON);
        }
    }

    public void scroll(int direction) {
        if (!open) {
            return;
        }
        if (isPointerOnDoll()) {
            doll.scroll(direction);
            sendDollRotation();
        } else if (isPointerOnMap()) {
            map.zoom(direction, pointerX, pointerY);
        } else {
            connection.send(new PacketWriter(ClientMessage.WHEEL).writeByte(direction));
        }
    }

    public boolean steerMap(Set<MenuKey> heldKeys) {
        if (map == null) {
            return false;
        }
        map.steer(heldKeys);
        return true;
    }

    public void pressKey(MenuKey key) {
        if (open) {
            connection.send(new PacketWriter(ClientMessage.KEY).writeByte(key.code()));
        }
    }

    public void submitText(String text) {
        if (!open || text.isBlank()) {
            return;
        }
        String limited = text.length() > TextField.MAX_LENGTH ? text.substring(0, TextField.MAX_LENGTH) : text;
        connection.send(new PacketWriter(ClientMessage.TEXT).writeString(limited));
    }

    public void bindKey(CapturedKey key) {
        capturingKey = false;
        connection.send(new PacketWriter(ClientMessage.BIND_KEY)
                .writeVarInt(key.code())
                .writeString(key.name())
                .writeString(key.conflict()));
    }

    public boolean close() {
        if (!open) {
            return true;
        }
        boolean dialogOpen = map != null && map.isLocked() || textField != null && textField.isPlaced();
        if (!dialogOpen) {
            reset();
        }
        connection.send(new PacketWriter(ClientMessage.CLOSE));
        return !dialogOpen;
    }

    private void click(int button) {
        if (!open) {
            return;
        }
        if (map != null) {
            map.reportViewNow();
        }
        sentX = pointerX;
        sentY = pointerY;
        connection.send(new PacketWriter(ClientMessage.CLICK)
                .writeByte(button)
                .writeFloat(pointerX)
                .writeFloat(pointerY)
                .writeString(targetAt(pointerX, pointerY)));
    }

    private void sendPointer() {
        sentX = pointerX;
        sentY = pointerY;
        sentAt = System.currentTimeMillis();
        connection.send(new PacketWriter(ClientMessage.POINTER).writeFloat(pointerX).writeFloat(pointerY));
    }

    private void sendDollRotation() {
        connection.send(new PacketWriter(ClientMessage.DOLL_ROTATION).writeFloat(doll.targetYaw()).writeByte(0));
    }

    private boolean isPointerOnDoll() {
        return open && !content.isModal() && doll.contains(pointerX, pointerY) && zoneUnderPointer() == null;
    }

    private boolean isPointerOnMap() {
        return map != null && !content.isModal() && !map.isLocked() && zoneUnderPointer() == null;
    }

    private String targetAt(double x, double y) {
        Zone zone = content.zoneAt(x, y);
        if (zone != null) {
            return zone.id();
        }
        return map != null && !content.isModal() ? map.markerAt(x, y) : null;
    }
}
