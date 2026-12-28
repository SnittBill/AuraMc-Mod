package net.auramc.mod.fabric.pack;

import net.auramc.mod.AuraMc;
import net.auramc.mod.pack.PackVariant;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.flag.FeatureFlagSet;
import org.jspecify.annotations.Nullable;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.Set;

record PackEntry(PackLocationInfo location) implements PackResources {

    private static final String ID_PREFIX = AuraMc.MOD_ID + "/";
    private static final String ICON_FILE = "pack.png";
    private static final String BUNDLED_ICON = "/auramc.png";

    static boolean isOwn(String packId) {
        return packId.startsWith(ID_PREFIX);
    }

    static String idOf(PackVariant variant) {
        return ID_PREFIX + variant.key();
    }

    static Pack create(PackVariant kind) {
        PackLocationInfo location = new PackLocationInfo(idOf(kind),
                Component.literal(AuraMc.NETWORK_NAME + " " + kind.title()), PackSource.BUILT_IN, Optional.empty());
        String description = kind == PackVariant.SOLID ? "Предметы и броня объёмные" : "Предметы плоские, FPS выше";
        Pack.Metadata metadata = new Pack.Metadata(Component.literal(description), PackCompatibility.COMPATIBLE,
                FeatureFlagSet.of(), List.of());
        return new Pack(location, new EntrySupplier(), metadata, new PackSelectionConfig(false, Pack.Position.TOP, false));
    }

    @Override
    public @Nullable IoSupplier<InputStream> getRootResource(String... path) {
        boolean isIcon = path.length == 1 && path[0].equals(ICON_FILE);
        return isIcon ? () -> PackEntry.class.getResourceAsStream(BUNDLED_ICON) : null;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier id) {
        return null;
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return Set.of();
    }

    @Override
    public <T> @Nullable T getMetadataSection(MetadataSectionType<T> type) {
        return null;
    }

    @Override
    public void close() {
    }

    private static final class EntrySupplier implements Pack.ResourcesSupplier {

        @Override
        public PackResources openPrimary(PackLocationInfo location) {
            return new PackEntry(location);
        }

        @Override
        public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
            return new PackEntry(location);
        }
    }
}
