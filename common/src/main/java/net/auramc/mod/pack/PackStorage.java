package net.auramc.mod.pack;

import net.auramc.mod.AuraMc;
import net.auramc.mod.io.Digests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

final class PackStorage {

    private static final String ARCHIVE_SUFFIX = ".zip";
    private static final String PARTIAL_SUFFIX = ".part";

    private final Path directory;
    private final Path gameDownloads;
    private final Map<String, Path> verifiedFiles = new ConcurrentHashMap<>();

    PackStorage(Path directory, Path gameDownloads) {
        this.directory = directory;
        this.gameDownloads = gameDownloads;
    }

    boolean contains(PackPart part) {
        return verifiedFiles.containsKey(part.sha1());
    }

    boolean containsAll(Collection<PackPart> parts) {
        return !parts.isEmpty() && parts.stream().allMatch(this::contains);
    }

    Path file(PackPart part) {
        return verifiedFiles.get(part.sha1());
    }

    void verify(Collection<PackPart> parts) {
        List<PackPart> unknown = parts.stream().distinct().filter(part -> !contains(part)).toList();
        unknown.parallelStream().forEach(this::verify);
    }

    private void verify(PackPart part) {
        Path own = ownFile(part);
        if (isIntact(own, part) || isIntact(gameDownloads.resolve(part.id()).resolve(part.sha1()), part)) {
            return;
        }
        deleteDamaged(own);
    }

    private boolean isIntact(Path file, PackPart part) {
        try {
            boolean present = Files.isRegularFile(file) && (!part.hasKnownSize() || Files.size(file) == part.size());
            if (present && Digests.sha1(file).equals(part.sha1())) {
                verifiedFiles.put(part.sha1(), file);
                return true;
            }
        } catch (IOException e) {
            AuraMc.LOGGER.warn("Pack file {} is not readable", file.getFileName(), e);
        }
        return false;
    }

    private static void deleteDamaged(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            AuraMc.LOGGER.warn("Damaged pack file {} is not deleted", file.getFileName(), e);
        }
    }

    Path partialFile(PackPart part) throws IOException {
        Files.createDirectories(directory);
        return directory.resolve(part.sha1() + PARTIAL_SUFFIX);
    }

    void accept(PackPart part, Path downloaded) throws IOException {
        Path file = ownFile(part);
        Files.move(downloaded, file, StandardCopyOption.REPLACE_EXISTING);
        verifiedFiles.put(part.sha1(), file);
    }

    void deleteExcept(Set<String> keptHashes) {
        try (Stream<Path> files = Files.list(directory)) {
            for (Path file : files.toList()) {
                String name = file.getFileName().toString();
                if (!name.endsWith(ARCHIVE_SUFFIX) || !keptHashes.contains(hashOf(name))) {
                    Files.deleteIfExists(file);
                }
            }
        } catch (IOException e) {
            AuraMc.LOGGER.warn("Outdated packs are not deleted", e);
        }
    }

    private static String hashOf(String fileName) {
        return fileName.substring(0, fileName.length() - ARCHIVE_SUFFIX.length());
    }

    private Path ownFile(PackPart part) {
        return directory.resolve(part.sha1() + ARCHIVE_SUFFIX);
    }
}
