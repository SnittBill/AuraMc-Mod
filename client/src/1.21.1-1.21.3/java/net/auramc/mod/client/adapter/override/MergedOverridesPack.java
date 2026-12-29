package net.auramc.mod.client.adapter.override;

import net.auramc.mod.AuraMc;
import net.auramc.mod.client.adapter.EmptyPack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jspecify.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class MergedOverridesPack extends EmptyPack {

    private static final String ID = AuraMc.MOD_ID + "/overrides";

    private final Map<ResourceLocation, byte[]> files;

    private MergedOverridesPack(Map<ResourceLocation, byte[]> files) {
        super(new PackLocationInfo(ID, Component.literal(AuraMc.NETWORK_NAME), PackSource.BUILT_IN,
                Optional.empty()));
        this.files = files;
    }

    public static PackResources of(List<PackResources> packs) {
        Map<ResourceLocation, List<IoSupplier<InputStream>>> sources = new HashMap<>();
        for (PackResources pack : packs) {
            pack.listResources(PackType.CLIENT_RESOURCES, ResourceLocation.DEFAULT_NAMESPACE, ItemModelFile.DIRECTORY,
                    (id, source) -> sources.computeIfAbsent(id, key -> new ArrayList<>()).add(source));
        }
        Map<ResourceLocation, byte[]> files = new HashMap<>();
        sources.forEach((id, versions) -> {
            if (versions.size() > 1 && id.getPath().endsWith(ItemModelFile.EXTENSION)) {
                merge(id, versions, files);
            }
        });
        return new MergedOverridesPack(files);
    }

    private static void merge(ResourceLocation id, List<IoSupplier<InputStream>> versions,
                              Map<ResourceLocation, byte[]> files) {
        try {
            Map<Object, ModelOverride> merged = new LinkedHashMap<>();
            ItemModelFile top = null;
            for (IoSupplier<InputStream> version : versions) {
                top = ItemModelFile.read(version);
                top.overrides().forEach(override -> merged.put(override.isNumbered()
                        ? override.number() : override.predicate(), override));
            }
            if (!merged.isEmpty()) {
                List<ModelOverride> sorted = merged.values().stream()
                        .sorted(Comparator.comparingInt(ModelOverride::number))
                        .toList();
                files.put(id, top.withOverrides(sorted).toBytes());
            }
        } catch (IOException | RuntimeException e) {
            AuraMc.LOGGER.warn("Item model {} is not merged", id, e);
        }
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, ResourceLocation id) {
        byte[] file = type == PackType.CLIENT_RESOURCES ? files.get(id) : null;
        return file == null ? null : () -> new ByteArrayInputStream(file);
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        if (type == PackType.CLIENT_RESOURCES) {
            files.forEach((id, file) -> {
                if (id.getNamespace().equals(namespace) && id.getPath().startsWith(path + "/")) {
                    output.accept(id, () -> new ByteArrayInputStream(file));
                }
            });
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == PackType.CLIENT_RESOURCES ? Set.of(ResourceLocation.DEFAULT_NAMESPACE) : Set.of();
    }
}
