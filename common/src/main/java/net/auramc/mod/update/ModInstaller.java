package net.auramc.mod.update;

import net.auramc.mod.AuraMc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

final class ModInstaller {

    private static final String JAR_EXTENSION = ".jar";

    private final Path installedJar;

    ModInstaller(Path installedJar) {
        this.installedJar = installedJar;
    }

    boolean canInstall() {
        return installedJar.toString().endsWith(JAR_EXTENSION) && Files.isRegularFile(installedJar)
                && Files.isWritable(installedJar);
    }

    void installOnExit(Path update) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> install(update), "AuraMC update"));
    }

    private void install(Path update) {
        try {
            Files.move(update, installedJar, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            overwrite(update);
        }
    }

    private void overwrite(Path update) {
        try {
            Files.write(installedJar, Files.readAllBytes(update));
            Files.delete(update);
        } catch (IOException e) {
            AuraMc.LOGGER.error("Mod update is not installed", e);
        }
    }
}
