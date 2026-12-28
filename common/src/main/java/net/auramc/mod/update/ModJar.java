package net.auramc.mod.update;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.auramc.mod.AuraMc;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

final class ModJar {

    private static final String DESCRIPTOR = "fabric.mod.json";

    private ModJar() {
    }

    static Optional<ModVersion> readVersion(Path jar) throws IOException {
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            ZipEntry entry = zip.getEntry(DESCRIPTOR);
            if (entry == null) {
                return Optional.empty();
            }
            try (InputStream in = zip.getInputStream(entry);
                 Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject descriptor = JsonParser.parseReader(reader).getAsJsonObject();
                return AuraMc.MOD_ID.equals(descriptor.get("id").getAsString())
                        ? ModVersion.parse(descriptor.get("version").getAsString())
                        : Optional.empty();
            }
        } catch (JsonParseException | IllegalStateException | NullPointerException e) {
            throw new IOException("Malformed mod descriptor", e);
        }
    }
}
