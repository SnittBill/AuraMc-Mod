package net.auramc.mod.update;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import net.auramc.mod.Endpoints;
import net.auramc.mod.io.HttpRequests;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

final class GitHubReleases {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);
    private static final int STATUS_OK = 200;
    private static final int STATUS_NOT_FOUND = 404;
    private static final long MAX_SIZE = 32L << 20;
    private static final String DIGEST_PREFIX = "sha256:";
    private static final Pattern SHA_256 = Pattern.compile("[0-9a-f]{64}");

    private final HttpClient http;
    private final String assetName;

    GitHubReleases(HttpClient http, String assetName) {
        this.http = http;
        this.assetName = assetName;
    }

    Optional<ModRelease> latest() throws IOException, InterruptedException {
        HttpRequest request = HttpRequests.get(Endpoints.LATEST_RELEASE, TIMEOUT)
                .header("Accept", "application/vnd.github+json")
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == STATUS_NOT_FOUND) {
            return Optional.empty();
        }
        if (response.statusCode() != STATUS_OK) {
            throw new IOException("Unexpected status " + response.statusCode());
        }
        try {
            return Optional.ofNullable(new Gson().fromJson(response.body(), Release.class)).flatMap(this::toModRelease);
        } catch (JsonParseException e) {
            throw new IOException("Malformed release", e);
        }
    }

    private Optional<ModRelease> toModRelease(Release release) {
        if (release.draft || release.prerelease || release.tag == null || release.assets == null) {
            return Optional.empty();
        }
        return ModVersion.parse(release.tag).flatMap(version -> release.assets.stream()
                .filter(asset -> assetName.equals(asset.name) && asset.isTrusted())
                .findFirst()
                .map(asset -> new ModRelease(version, asset.url, asset.sha256(), asset.size)));
    }

    private static final class Release {

        @SerializedName("tag_name")
        private String tag;
        private boolean draft;
        private boolean prerelease;
        private List<Asset> assets;
    }

    private static final class Asset {

        private String name;
        private long size;
        private String digest;
        @SerializedName("browser_download_url")
        private String url;

        private boolean isTrusted() {
            return url != null && url.startsWith(Endpoints.RELEASE_FILES)
                    && size > 0 && size <= MAX_SIZE
                    && digest != null && digest.startsWith(DIGEST_PREFIX) && SHA_256.matcher(sha256()).matches();
        }

        private String sha256() {
            return digest.substring(DIGEST_PREFIX.length());
        }
    }
}
