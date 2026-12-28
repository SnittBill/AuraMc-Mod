package net.auramc.mod.update;

import net.auramc.mod.AuraMc;
import net.auramc.mod.io.DaemonThreads;
import net.auramc.mod.io.Digests;
import net.auramc.mod.io.HttpRequests;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ModUpdater {

    private static final Duration TIMEOUT = Duration.ofSeconds(20);
    private static final String DOWNLOADED_FILE = "update.jar";
    private static final int STATUS_OK = 200;
    private static final int WORKERS = 2;
    private static final int BUFFER_SIZE = 1 << 16;

    private final ExecutorService workers = Executors.newFixedThreadPool(WORKERS,
            DaemonThreads.named("AuraMC update check", Thread.MIN_PRIORITY + 1));
    private final HttpClient http = HttpRequests.client(workers, HttpClient.Redirect.NORMAL);
    private final GitHubReleases releases;
    private final ModInstaller installer;
    private final ModVersion currentVersion;
    private final Path downloadedJar;

    private volatile UpdateStatus status = UpdateStatus.NONE;
    private volatile ModRelease release;
    private volatile double progress;

    public ModUpdater(Path directory, Path installedJar, ModVersion currentVersion, String assetName) {
        this.currentVersion = currentVersion;
        releases = new GitHubReleases(http, assetName);
        installer = new ModInstaller(installedJar);
        downloadedJar = directory.resolve(DOWNLOADED_FILE);
    }

    public UpdateStatus status() {
        return status;
    }

    public String newVersion() {
        return release == null ? "" : release.version().toString();
    }

    public double progress() {
        return progress;
    }

    public void check() {
        if (!installer.canInstall()) {
            return;
        }
        workers.execute(() -> {
            try {
                releases.latest().filter(latest -> latest.version().isNewerThan(currentVersion)).ifPresent(latest -> {
                    release = latest;
                    status = UpdateStatus.AVAILABLE;
                });
            } catch (IOException e) {
                AuraMc.LOGGER.info("Mod releases are not available: {}", e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    public void download() {
        if (status != UpdateStatus.AVAILABLE && status != UpdateStatus.FAILED) {
            return;
        }
        status = UpdateStatus.DOWNLOADING;
        progress = 0;
        workers.execute(() -> {
            try {
                download(release);
                installer.installOnExit(downloadedJar);
                status = UpdateStatus.READY;
            } catch (IOException e) {
                AuraMc.LOGGER.warn("Mod update is not downloaded", e);
                status = UpdateStatus.FAILED;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                status = UpdateStatus.FAILED;
            }
        });
    }

    private void download(ModRelease wanted) throws IOException, InterruptedException {
        Files.createDirectories(downloadedJar.getParent());
        HttpResponse<InputStream> response = http.send(HttpRequests.get(wanted.url(), TIMEOUT).build(),
                HttpResponse.BodyHandlers.ofInputStream());
        MessageDigest digest = Digests.create(Digests.SHA_256);
        try (InputStream in = response.body()) {
            if (response.statusCode() != STATUS_OK) {
                throw new IOException("Unexpected status " + response.statusCode());
            }
            receive(in, digest, wanted.size());
        }
        if (!Digests.toHex(digest).equals(wanted.sha256())) {
            throw new IOException("Update checksum does not match");
        }
        ModVersion version = ModJar.readVersion(downloadedJar)
                .orElseThrow(() -> new IOException("Update is not this mod"));
        if (!version.equals(wanted.version())) {
            throw new IOException("Update has version " + version + " instead of " + wanted.version());
        }
    }

    private void receive(InputStream in, MessageDigest digest, long size) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];
        long received = 0;
        try (OutputStream out = Files.newOutputStream(downloadedJar)) {
            for (int read = in.read(buffer); read > 0; read = in.read(buffer)) {
                received += read;
                if (received > size) {
                    throw new IOException("Update is larger than declared");
                }
                digest.update(buffer, 0, read);
                out.write(buffer, 0, read);
                progress = (double) received / size;
            }
        }
    }
}
