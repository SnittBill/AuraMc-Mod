package net.auramc.mod.pack;

import net.auramc.mod.AuraMc;
import net.auramc.mod.io.DaemonThreads;
import net.auramc.mod.io.HttpRequests;
import net.auramc.mod.io.JsonFile;

import java.io.IOException;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Stream;

public final class PackManager {

    private static final String SETTINGS_FILE = "packs.json";
    private static final String STORAGE_DIRECTORY = "packs";
    private static final String GAME_DOWNLOADS = "downloads";
    private static final int WORKERS = 3;
    private static final long REFRESH_INTERVAL_MS = 20_000;

    private final ExecutorService workers = Executors.newFixedThreadPool(WORKERS,
            DaemonThreads.named("AuraMC packs", Thread.MIN_PRIORITY + 1));
    private final JsonFile<PackSettings> settingsFile;
    private final PackCatalog catalog;
    private final PackStorage storage;
    private final PackDownloader downloader;
    private final RetryPolicy retries = new RetryPolicy();
    private final Set<String> downloadedByGame = ConcurrentHashMap.newKeySet();

    private PackSettings settings = new PackSettings();
    private CompletableFuture<Void> check = CompletableFuture.completedFuture(null);
    private List<PackPart> loaded = List.of();
    private List<PackPart> rejected = List.of();
    private boolean catalogReceived;
    private volatile boolean downloading;
    private volatile long checkedAt;

    public PackManager(Path directory, Path gameDirectory, int protocolVersion) {
        HttpClient http = HttpRequests.client(workers, HttpClient.Redirect.NEVER);
        settingsFile = new JsonFile<>(directory.resolve(SETTINGS_FILE), PackSettings.class);
        storage = new PackStorage(directory.resolve(STORAGE_DIRECTORY), gameDirectory.resolve(GAME_DOWNLOADS));
        catalog = new PackCatalog(http, protocolVersion);
        downloader = new PackDownloader(http, storage);
    }

    public void start() {
        try {
            settingsFile.read().filter(PackSettings::isComplete).ifPresent(saved -> settings = saved);
        } catch (IOException e) {
            AuraMc.LOGGER.warn("Pack settings are not readable, using defaults", e);
        }
        settings.beginLaunch();
        save();
        List<PackPart> known = Stream.concat(settings.selectedParts().stream(), settings.lastLoaded().stream()).toList();
        checkedAt = System.currentTimeMillis();
        check = CompletableFuture.allOf(
                CompletableFuture.runAsync(this::updateCatalog, workers),
                CompletableFuture.runAsync(() -> storage.verify(known), workers));
    }

    public void awaitCheck(long timeoutMs) {
        try {
            check.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            AuraMc.LOGGER.info("Pack catalog is late, using the previous pack");
        } catch (ExecutionException e) {
            AuraMc.LOGGER.warn("Pack check failed", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void refresh() {
        long now = System.currentTimeMillis();
        if (!isEnabled() || !check.isDone() || downloading || now - checkedAt < REFRESH_INTERVAL_MS) {
            return;
        }
        checkedAt = now;
        retries.reset();
        check = CompletableFuture.runAsync(this::updateCatalog, workers);
    }

    private void updateCatalog() {
        try {
            Optional<Map<String, List<PackPart>>> sets = catalog.fetch();
            if (sets.isPresent()) {
                applyCatalog(sets.get());
                storage.verify(selectedParts());
            }
        } catch (IOException e) {
            AuraMc.LOGGER.warn("Pack catalog is not available", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private synchronized void applyCatalog(Map<String, List<PackPart>> sets) {
        catalogReceived = true;
        if (!sets.equals(settings.sets())) {
            settings.setSets(sets);
            retries.reset();
            save();
        }
    }

    public void tick() {
        downloader.abortIfStalled(workers);
        if (downloading || !check.isDone() || !retries.isAttemptAllowed()) {
            return;
        }
        List<PackPart> missing = missingParts();
        if (!missing.isEmpty()) {
            downloading = true;
            downloader.prepare(missing);
            workers.execute(() -> download(missing));
        }
    }

    private void download(List<PackPart> missing) {
        try {
            storage.verify(missing);
            for (PackPart part : missing) {
                if (!storage.contains(part)) {
                    downloader.download(part);
                }
            }
            retries.reset();
            deleteOutdated();
        } catch (IOException e) {
            retries.recordFailure();
            AuraMc.LOGGER.warn("Pack is not downloaded", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            downloading = false;
        }
    }

    private synchronized void deleteOutdated() {
        Set<String> kept = new HashSet<>();
        Stream.concat(settings.sets().values().stream(), Stream.of(settings.lastLoaded(), loaded))
                .flatMap(List::stream)
                .forEach(part -> kept.add(part.sha1()));
        storage.deleteExcept(kept);
    }

    private synchronized List<PackPart> selectedParts() {
        return settings.selectedParts();
    }

    private List<PackPart> missingParts() {
        return selectedParts().stream()
                .filter(part -> !storage.contains(part) && !downloadedByGame.contains(part.sha1()))
                .toList();
    }

    public synchronized List<Path> open() {
        List<PackPart> selected = selectedParts();
        if (!storage.containsAll(selected)) {
            storage.verify(selected);
        }
        loaded = usableParts(selected);
        if (!loaded.isEmpty() && !loaded.equals(settings.lastLoaded())) {
            settings.setLastLoaded(loaded);
            save();
        }
        return loaded.stream().map(storage::file).toList();
    }

    private List<PackPart> usableParts(List<PackPart> selected) {
        if (storage.containsAll(selected)) {
            return selected;
        }
        boolean previousUsable = settings.isEnabled() && storage.containsAll(settings.lastLoaded());
        return previousUsable ? List.copyOf(settings.lastLoaded()) : List.of();
    }

    public synchronized void markUnloaded() {
        loaded = List.of();
    }

    public synchronized boolean isReloadNeeded() {
        List<PackPart> selected = selectedParts();
        return !downloading && check.isDone() && storage.containsAll(selected)
                && !selected.equals(loaded) && !selected.equals(rejected);
    }

    public synchronized void markReloadRequested() {
        rejected = selectedParts();
    }

    public synchronized PackVariant variant() {
        return settings.variant();
    }

    public synchronized PackVariant kind() {
        return settings.kind();
    }

    public synchronized boolean isEnabled() {
        return settings.isEnabled();
    }

    public synchronized int launches() {
        return settings.launches();
    }

    public synchronized boolean isActive() {
        return !loaded.isEmpty() && loaded.equals(selectedParts());
    }

    public synchronized boolean isDownloaded() {
        return !settings.isEnabled() || storage.containsAll(selectedParts());
    }

    public synchronized boolean isAvailable(PackVariant variant) {
        return variant == PackVariant.SOLID || !settings.set(variant.key()).isEmpty();
    }

    public boolean isPending() {
        return !check.isDone() || downloading || isReloadNeeded() || !retries.hasFailures() && !missingParts().isEmpty();
    }

    public double progress() {
        return downloading ? downloader.progress() : -1;
    }

    public long totalBytes() {
        return downloader.totalBytes();
    }

    public synchronized void choose(PackVariant variant) {
        if (variant != settings.variant()) {
            settings.choose(variant);
            rejected = List.of();
            retries.reset();
            save();
        }
    }

    public synchronized boolean isServerPackLoaded(String packId, String url, String sha1) {
        String hash = sha1 == null ? "" : sha1.toLowerCase(Locale.ROOT);
        Optional<String> set = ServerPacks.setOf(packId);
        Optional<PackVariant> variant = set.flatMap(ServerPacks::variantOf);
        if (loaded.stream().anyMatch(part -> part.sha1().equals(hash))) {
            variant.ifPresent(this::rememberServerVariant);
            return true;
        }
        PackPart part = new PackPart(packId, url, hash, 0);
        if (set.isEmpty() || !settings.isEnabled() || !part.isValid()) {
            return false;
        }
        if (variant.isPresent() && isReplacedByOwnPack(variant.get(), packId)) {
            return true;
        }
        downloadedByGame.add(hash);
        if (!catalogReceived) {
            settings.rememberPart(set.get(), part);
            rejected = selectedParts();
            save();
        }
        return false;
    }

    private boolean isReplacedByOwnPack(PackVariant offered, String packId) {
        boolean changedOnServer = settings.serverVariant() != null && settings.serverVariant() != offered;
        rememberServerVariant(offered);
        if (offered == settings.variant()) {
            return false;
        }
        if (changedOnServer) {
            choose(offered);
            return false;
        }
        return isActive() && selectedParts().stream().noneMatch(part -> part.id().equals(packId));
    }

    private void rememberServerVariant(PackVariant variant) {
        if (settings.serverVariant() != variant) {
            settings.setServerVariant(variant);
            save();
        }
    }

    private void save() {
        try {
            settingsFile.write(settings);
        } catch (IOException e) {
            AuraMc.LOGGER.warn("Pack settings are not saved", e);
        }
    }
}
