package net.auramc.mod.client.adapter;

import net.minecraft.SharedConstants;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import org.jspecify.annotations.Nullable;

public final class PackFormats {

    private PackFormats() {
    }

    public static Pack.@Nullable Metadata readMetadata(PackLocationInfo location, Pack.ResourcesSupplier supplier) {
        return Pack.readPackMetadata(location, supplier,
                SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES), PackType.CLIENT_RESOURCES);
    }
}
