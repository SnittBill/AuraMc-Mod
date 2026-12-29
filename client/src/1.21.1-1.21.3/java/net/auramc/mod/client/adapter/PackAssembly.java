package net.auramc.mod.client.adapter;

import net.auramc.mod.client.adapter.override.MergedOverridesPack;
import net.minecraft.server.packs.PackResources;

import java.util.List;
import java.util.stream.Stream;

public final class PackAssembly {

    private PackAssembly() {
    }

    public static List<PackResources> complete(List<PackResources> packs) {
        return packs.isEmpty() ? packs : Stream.concat(packs.stream(), Stream.of(MergedOverridesPack.of(packs))).toList();
    }
}
