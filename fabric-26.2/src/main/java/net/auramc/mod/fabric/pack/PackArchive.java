package net.auramc.mod.fabric.pack;

import net.auramc.mod.AuraMc;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;

record PackArchive(PackResources archive) implements PackResources {

    private static final boolean SODIUM_LOADED = FabricLoader.getInstance().isModLoaded("sodium");

    static Optional<PackResources> open(Pack entry, int number, Path file) {
        PackLocationInfo location = new PackLocationInfo(entry.getId() + "/" + number, entry.getTitle(),
                PackSource.BUILT_IN, Optional.empty());
        Pack.ResourcesSupplier supplier = new FilePackResources.FileResourcesSupplier(file);
        Pack.Metadata metadata = Pack.readPackMetadata(location, supplier,
                SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES), PackType.CLIENT_RESOURCES);
        if (metadata == null) {
            AuraMc.LOGGER.warn("Pack file {} has no description", file.getFileName());
            return Optional.empty();
        }
        PackResources resources = supplier.openFull(location, metadata);
        return Optional.of(SODIUM_LOADED ? new PackArchive(resources) : resources);
    }

    @Override
    public @Nullable IoSupplier<InputStream> getRootResource(String... path) {
        return archive.getRootResource(path);
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier id) {
        return archive.getResource(type, id);
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        archive.listResources(type, namespace, path, output);
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return archive.getNamespaces(type);
    }

    @Override
    public <T> @Nullable T getMetadataSection(MetadataSectionType<T> type) throws IOException {
        return archive.getMetadataSection(type);
    }

    @Override
    public PackLocationInfo location() {
        return archive.location();
    }

    @Override
    public void close() {
        archive.close();
    }
}
