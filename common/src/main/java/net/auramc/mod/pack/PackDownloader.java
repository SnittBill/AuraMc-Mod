package net.auramc.mod.pack;

import net.auramc.mod.AuraMc;
import net.auramc.mod.io.Digests;
import net.auramc.mod.io.HttpRequests;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Collection;
import java.util.concurrent.Executor;

final class PackDownloader {

    private static final Duration TIMEOUT = Duration.ofSeconds(20);
    private static final long STALL_MS = 20_000;
    private static final int STATUS_OK = 200;
    private static final int STATUS_PARTIAL_CONTENT = 206;
    private static final int BUFFER_SIZE = 1 << 16;

    private final HttpClient http;
    private final PackStorage storage;
    private volatile InputStream activeStream;
    private volatile long receivedAt;
    private volatile long downloadedBytes;
    private volatile long totalBytes;

    PackDownloader(HttpClient http, PackStorage storage) {
        this.http = http;
        this.storage = storage;
    }

    void prepare(Collection<PackPart> parts) {
        downloadedBytes = 0;
        totalBytes = parts.stream().mapToLong(PackPart::size).sum();
    }

    double progress() {
        return totalBytes <= 0 ? -1 : Math.min(1, (double) downloadedBytes / totalBytes);
    }

    long totalBytes() {
        return totalBytes;
    }

    void download(PackPart part) throws IOException, InterruptedException {
        Path partial = storage.partialFile(part);
        long offset = resumeOffset(part, partial);
        HttpRequest.Builder request = HttpRequests.get(part.url(), TIMEOUT);
        if (offset > 0) {
            request.header("Range", "bytes=" + offset + "-");
        }
        HttpResponse<InputStream> response = http.send(request.build(), HttpResponse.BodyHandlers.ofInputStream());
        boolean resumed = offset > 0 && response.statusCode() == STATUS_PARTIAL_CONTENT;
        long size = part.hasKnownSize() ? part.size() : response.headers().firstValueAsLong("Content-Length").orElse(0);
        MessageDigest digest = Digests.create(Digests.SHA_1);
        long received;
        markReceived();
        activeStream = response.body();
        try (InputStream in = response.body()) {
            if (!resumed && response.statusCode() != STATUS_OK) {
                throw new IOException("Unexpected status " + response.statusCode());
            }
            if (resumed) {
                Digests.update(digest, partial);
                addProgress(offset);
            }
            if (!part.hasKnownSize()) {
                totalBytes += size;
            }
            long start = resumed ? offset : 0;
            received = start + copy(in, partial, resumed, digest, (size > 0 ? size : PackPart.MAX_SIZE) - start);
        } finally {
            activeStream = null;
        }
        finish(part, partial, received, digest);
    }

    private static long resumeOffset(PackPart part, Path partial) throws IOException {
        long size = part.hasKnownSize() && Files.isRegularFile(partial) ? Files.size(partial) : 0;
        return size < part.size() ? size : 0;
    }

    private long copy(InputStream in, Path partial, boolean append, MessageDigest digest, long limit) throws IOException {
        long copied = 0;
        byte[] buffer = new byte[BUFFER_SIZE];
        try (OutputStream out = append
                ? Files.newOutputStream(partial, StandardOpenOption.APPEND)
                : Files.newOutputStream(partial)) {
            for (int read = in.read(buffer); read > 0; read = in.read(buffer)) {
                copied += read;
                if (copied > limit) {
                    throw new IOException("Pack is larger than declared");
                }
                digest.update(buffer, 0, read);
                out.write(buffer, 0, read);
                addProgress(read);
            }
        }
        return copied;
    }

    private void finish(PackPart part, Path partial, long received, MessageDigest digest) throws IOException {
        if (part.hasKnownSize() && received < part.size()) {
            throw new IOException("Connection closed at " + received + " of " + part.size() + " bytes");
        }
        if (!Digests.toHex(digest).equals(part.sha1())) {
            Files.deleteIfExists(partial);
            throw new IOException("Pack checksum does not match");
        }
        storage.accept(part, partial);
    }

    private void addProgress(long bytes) {
        downloadedBytes += bytes;
        markReceived();
    }

    private void markReceived() {
        receivedAt = System.currentTimeMillis();
    }

    void abortIfStalled(Executor executor) {
        InputStream stream = activeStream;
        if (stream == null || System.currentTimeMillis() - receivedAt <= STALL_MS) {
            return;
        }
        markReceived();
        executor.execute(() -> {
            try {
                stream.close();
            } catch (IOException e) {
                AuraMc.LOGGER.warn("Stalled pack download is not closed", e);
            }
        });
    }
}
