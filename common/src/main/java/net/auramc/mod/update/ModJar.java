package net.auramc.mod.update;

import net.auramc.mod.AuraMc;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

final class ModJar {

    private ModJar() {
    }

    static Optional<ModVersion> readVersion(Path jar) throws IOException {
        try (JarFile file = new JarFile(jar.toFile())) {
            return Optional.ofNullable(file.getManifest())
                    .map(Manifest::getMainAttributes)
                    .filter(attributes -> AuraMc.MOD_ID.equals(attributes.getValue(Attributes.Name.IMPLEMENTATION_TITLE)))
                    .map(attributes -> attributes.getValue(Attributes.Name.IMPLEMENTATION_VERSION))
                    .flatMap(ModVersion::parse);
        }
    }
}
