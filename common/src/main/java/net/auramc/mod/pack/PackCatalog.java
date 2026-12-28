package net.auramc.mod.pack;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import net.auramc.mod.Endpoints;
import net.auramc.mod.io.HttpRequests;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

final class PackCatalog {

    private static final Duration TIMEOUT = Duration.ofSeconds(6);
    private static final int STATUS_OK = 200;

    private final HttpClient http;
    private final int protocolVersion;

    PackCatalog(HttpClient http, int protocolVersion) {
        this.http = http;
        this.protocolVersion = protocolVersion;
    }

    Optional<Map<String, List<PackPart>>> fetch() throws IOException, InterruptedException {
        HttpResponse<String> response = http.send(HttpRequests.get(Endpoints.PACK_CATALOG, TIMEOUT).build(),
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != STATUS_OK) {
            throw new IOException("Unexpected status " + response.statusCode());
        }
        try {
            return parse(response.body());
        } catch (JsonParseException | IllegalStateException | ClassCastException e) {
            throw new IOException("Malformed pack catalog", e);
        }
    }

    private Optional<Map<String, List<PackPart>>> parse(String json) throws IOException {
        JsonObject protocols = JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("protocols");
        JsonObject own = protocols == null ? null : protocols.getAsJsonObject(Integer.toString(protocolVersion));
        if (own == null) {
            return Optional.empty();
        }
        Map<String, List<PackPart>> sets = new Gson().fromJson(own, new TypeToken<TreeMap<String, List<PackPart>>>() {
        }.getType());
        boolean valid = sets.values().stream()
                .allMatch(parts -> parts != null && parts.stream().allMatch(part -> part != null && part.isValid()));
        if (!valid) {
            throw new IOException("Pack catalog has an untrusted entry");
        }
        if (sets.getOrDefault(PackVariant.SOLID.key(), List.of()).isEmpty()) {
            throw new IOException("Pack catalog has no main pack");
        }
        return Optional.of(sets);
    }
}
