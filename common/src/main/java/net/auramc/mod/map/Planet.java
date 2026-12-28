package net.auramc.mod.map;

import net.auramc.mod.protocol.PacketReader;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class Planet {

    private final String world;
    private final double minX;
    private final double minZ;
    private final double maxX;
    private final double maxZ;
    private final List<TileLevel> levels;
    private List<Sector> sectors = List.of();

    private Planet(PacketReader in) {
        world = in.readString();
        minX = in.readFloat();
        minZ = in.readFloat();
        maxX = in.readFloat();
        maxZ = in.readFloat();
        int tileSize = in.readVarInt();
        levels = new ArrayList<>(in.readList(level -> TileLevel.read(level, tileSize)));
    }

    static Planet read(PacketReader in) {
        return new Planet(in);
    }

    public String world() {
        return world;
    }

    public double minX() {
        return minX;
    }

    public double minZ() {
        return minZ;
    }

    public double maxX() {
        return maxX;
    }

    public double maxZ() {
        return maxZ;
    }

    public double width() {
        return maxX - minX;
    }

    public double height() {
        return maxZ - minZ;
    }

    public double centerX() {
        return (minX + maxX) / 2;
    }

    public double centerZ() {
        return (minZ + maxZ) / 2;
    }

    public List<Sector> sectors() {
        return sectors;
    }

    void setSectors(List<Sector> value) {
        sectors = value;
    }

    public Optional<TileLevel> firstLevelOf(String... ids) {
        return Stream.of(ids).flatMap(id -> levels.stream().filter(level -> level.id().equals(id))).findFirst();
    }
}
