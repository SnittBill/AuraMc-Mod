package net.auramc.mod.map;

import net.auramc.mod.protocol.PacketReader;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class PlanetAtlas {

    private final Map<String, Planet> planets = new HashMap<>();

    public void readPlanet(PacketReader in) {
        Planet planet = Planet.read(in);
        planets.put(planet.world(), planet);
    }

    public void readSectors(PacketReader in) {
        List<Sector> sectors = in.readList(Sector::read);
        planets.values().forEach(planet -> planet.setSectors(sectors));
    }

    public Optional<Planet> find(String world) {
        return Optional.ofNullable(planets.get(world));
    }

    public void clear() {
        planets.clear();
    }
}
