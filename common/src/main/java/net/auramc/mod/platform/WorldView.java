package net.auramc.mod.platform;

import net.auramc.mod.draw.Texture;

import java.util.Optional;
import java.util.UUID;

public interface WorldView {

    Optional<Position> entity(int entityId);

    Optional<Position> self();

    Optional<Texture> skin(UUID playerId);

    record Position(double x, double z, double yaw) {
    }
}
