package net.auramc.mod.protocol;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum ServerMessage {

    OPEN(0),
    SCENE_JSON(1),
    OVERLAY_JSON(2),
    CLOSE(3),
    PING(4),
    CAPTURE_KEY(5),
    KEY_BINDINGS(6),
    WELCOME(7),
    SCENE_JSON_DEFLATED(8),
    OVERLAY_JSON_DEFLATED(9),
    TEXT_FIELD(10),
    WEARABLE_RIG(11),
    WEARABLE(12),
    MODELS(13),
    HUD(14),
    PLANET(15),
    MINIMAP(16),
    MINIMAP_MARKS(17),
    SECTORS(18),
    PLANET_MAP(19),
    MAP_CAMERA(20),
    MAP_MARKERS(21),
    SCENE(22),
    OVERLAY(23),
    UNCHANGED(24),
    EDIT_HUD(25),
    DOLL(26);

    private static final Map<Integer, ServerMessage> BY_ID = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(message -> message.id, Function.identity()));

    private final int id;

    ServerMessage(int id) {
        this.id = id;
    }

    public static Optional<ServerMessage> byId(int id) {
        return Optional.ofNullable(BY_ID.get(id));
    }
}
