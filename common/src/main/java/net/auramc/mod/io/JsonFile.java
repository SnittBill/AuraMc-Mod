package net.auramc.mod.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

public final class JsonFile<T> {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String TEMPORARY_SUFFIX = ".tmp";

    private final Path path;
    private final Class<T> type;

    public JsonFile(Path path, Class<T> type) {
        this.path = path;
        this.type = type;
    }

    public Optional<T> read() throws IOException {
        if (!Files.exists(path)) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(GSON.fromJson(Files.readString(path), type));
        } catch (JsonParseException e) {
            throw new IOException("Malformed file: " + path.getFileName(), e);
        }
    }

    public void write(T value) throws IOException {
        Files.createDirectories(path.getParent());
        Path temporary = path.resolveSibling(path.getFileName() + TEMPORARY_SUFFIX);
        Files.writeString(temporary, GSON.toJson(value));
        Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
    }
}
