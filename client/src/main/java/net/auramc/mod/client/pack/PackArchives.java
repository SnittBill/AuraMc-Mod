package net.auramc.mod.client.pack;

import net.auramc.mod.AuraMc;
import net.auramc.mod.client.adapter.DelegatingPack;
import net.auramc.mod.client.adapter.PackFormats;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;

import java.nio.file.Path;
import java.util.Optional;

final class PackArchives {

    private final boolean hideArchives;

    PackArchives(boolean hideArchives) {
        this.hideArchives = hideArchives;
    }

    Optional<PackResources> open(Pack entry, int number, Path file) {
        PackLocationInfo location = new PackLocationInfo(entry.getId() + "/" + number, entry.getTitle(),
                PackSource.BUILT_IN, Optional.empty());
        Pack.ResourcesSupplier supplier = new FilePackResources.FileResourcesSupplier(file);
        Pack.Metadata metadata = PackFormats.readMetadata(location, supplier);
        if (metadata == null) {
            AuraMc.LOGGER.warn("Pack file {} has no description", file.getFileName());
            return Optional.empty();
        }
        PackResources resources = supplier.openFull(location, metadata);
        return Optional.of(hideArchives ? new DelegatingPack(resources) : resources);
    }
}
