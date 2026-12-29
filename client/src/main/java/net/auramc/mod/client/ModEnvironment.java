package net.auramc.mod.client;

import java.nio.file.Path;

public record ModEnvironment(Path gameDirectory, Path modFile, String modVersion, String releaseFile, boolean sodiumLoaded) {
}
