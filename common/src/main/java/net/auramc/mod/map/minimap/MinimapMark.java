package net.auramc.mod.map.minimap;

import net.auramc.mod.platform.WorldView;
import net.auramc.mod.protocol.PacketReader;

import java.util.Optional;
import java.util.UUID;

final class MinimapMark {

    private static final int NO_ENTITY = 0;
    private static final int OPAQUE = 0xFF000000;
    private static final double GLIDE_MS = 220;
    private static final double MAX_GLIDE_DISTANCE = 24;

    private final MarkKind kind;
    private final int entityId;
    private final double x;
    private final double z;
    private final int color;
    private final UUID playerId;
    private final long receivedAt = System.currentTimeMillis();
    private double startX;
    private double startZ;

    private MinimapMark(PacketReader in) {
        kind = MarkKind.byCode(in.readUnsignedByte()).orElse(null);
        entityId = in.readVarInt();
        x = in.readFloat();
        z = in.readFloat();
        color = OPAQUE | in.readRgb();
        playerId = kind == MarkKind.PLAYER ? new UUID(in.readLong(), in.readLong()) : null;
        startX = x;
        startZ = z;
    }

    static MinimapMark read(PacketReader in) {
        return new MinimapMark(in);
    }

    void glideFrom(MinimapMark previous, WorldView world) {
        WorldView.Position position = previous.position(world);
        if (Math.abs(position.x() - x) + Math.abs(position.z() - z) < MAX_GLIDE_DISTANCE) {
            startX = position.x();
            startZ = position.z();
        }
    }

    WorldView.Position position(WorldView world) {
        Optional<WorldView.Position> entity = hasEntity() ? world.entity(entityId) : Optional.empty();
        return entity.orElseGet(this::glidingPosition);
    }

    private WorldView.Position glidingPosition() {
        double progress = Math.min(1, (System.currentTimeMillis() - receivedAt) / GLIDE_MS);
        return new WorldView.Position(startX + (x - startX) * progress, startZ + (z - startZ) * progress, 0);
    }

    boolean hasEntity() {
        return entityId != NO_ENTITY;
    }

    int entityId() {
        return entityId;
    }

    MarkKind kind() {
        return kind;
    }

    int color() {
        return color;
    }

    UUID playerId() {
        return playerId;
    }
}
