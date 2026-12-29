package net.auramc.mod.client.adapter.override;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.minecraft.server.packs.resources.IoSupplier;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

record ItemModelFile(JsonObject json) {

    static final String DIRECTORY = "models/item";
    static final String EXTENSION = ".json";

    private static final String OVERRIDES = "overrides";

    static ItemModelFile read(IoSupplier<InputStream> source) throws IOException {
        try (Reader reader = new InputStreamReader(source.get(), StandardCharsets.UTF_8)) {
            return new ItemModelFile(JsonParser.parseReader(reader).getAsJsonObject());
        } catch (JsonParseException | IllegalStateException e) {
            throw new IOException("Malformed item model", e);
        }
    }

    List<ModelOverride> overrides() {
        return json.has(OVERRIDES)
                ? json.getAsJsonArray(OVERRIDES).asList().stream().map(ModelOverride::read).toList()
                : List.of();
    }

    ItemModelFile withOverrides(List<ModelOverride> overrides) {
        JsonArray array = new JsonArray(overrides.size());
        overrides.forEach(override -> array.add(override.toJson()));
        JsonObject copy = json.deepCopy();
        copy.add(OVERRIDES, array);
        return new ItemModelFile(copy);
    }

    byte[] toBytes() {
        return json.toString().getBytes(StandardCharsets.UTF_8);
    }
}
