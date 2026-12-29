package net.auramc.mod.client.pack;

import net.auramc.mod.AuraMc;
import net.auramc.mod.client.adapter.Game;
import net.auramc.mod.client.adapter.PackAssembly;
import net.auramc.mod.pack.PackManager;
import net.auramc.mod.pack.PackVariant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

public final class PackController {

    private static final long STARTUP_TIMEOUT_MS = 1500;
    private static final List<PackVariant> KINDS = List.of(PackVariant.SOLID, PackVariant.FLAT);

    private final PackManager packs;
    private final PackArchives archives;
    private final DownloadToast toast = new DownloadToast();

    public PackController(PackManager packs, boolean hideArchives) {
        this.packs = packs;
        archives = new PackArchives(hideArchives);
    }

    public void listPacks(Consumer<Pack> output) {
        KINDS.stream().filter(packs::isAvailable).map(PackEntry::create).forEach(output);
    }

    public void prepareStartup(List<String> selectedIds) {
        packs.awaitCheck(STARTUP_TIMEOUT_MS);
        String wanted = PackEntry.idOf(packs.variant());
        selectedIds.removeIf(id -> PackEntry.isOwn(id) && !id.equals(wanted));
        if (packs.isEnabled() && !selectedIds.contains(wanted)) {
            selectedIds.add(wanted);
        }
    }

    public List<PackResources> openSelected(Collection<Pack> selected, List<PackResources> opened) {
        List<PackResources> result = new ArrayList<>();
        boolean found = false;
        int index = 0;
        for (Pack pack : selected) {
            PackResources resources = opened.get(index++);
            if (!PackEntry.isOwn(pack.getId())) {
                result.add(resources);
                continue;
            }
            resources.close();
            if (!found) {
                found = true;
                result.addAll(openArchives(pack));
            }
        }
        if (!found) {
            packs.markUnloaded();
        }
        return result;
    }

    private List<PackResources> openArchives(Pack pack) {
        List<PackResources> opened = new ArrayList<>();
        for (Path file : packs.open()) {
            archives.open(pack, opened.size(), file).ifPresent(opened::add);
        }
        AuraMc.LOGGER.info("Resource pack {}: {} files", packs.variant().key(), opened.size());
        return PackAssembly.complete(opened);
    }

    public void onSelectionChanged(PackRepository repository, List<String> savedIds) {
        if (repository != Minecraft.getInstance().getResourcePackRepository()) {
            return;
        }
        Set<String> ids = new LinkedHashSet<>(repository.getSelectedIds());
        PackVariant chosen = chosenVariant(ids);
        KINDS.stream().filter(kind -> kind != chosen).map(PackEntry::idOf).forEach(ids::remove);
        repository.setSelected(ids);
        packs.choose(chosen);
        List<String> selectedIds = repository.getSelectedPacks().stream()
                .filter(pack -> !pack.isFixedPosition())
                .map(Pack::getId)
                .toList();
        if (!packs.isDownloaded() && foreignIds(selectedIds).equals(foreignIds(savedIds))) {
            savedIds.clear();
            savedIds.addAll(selectedIds);
        }
    }

    private PackVariant chosenVariant(Set<String> ids) {
        List<PackVariant> selected = KINDS.stream().filter(kind -> ids.contains(PackEntry.idOf(kind))).toList();
        return selected.stream()
                .filter(kind -> kind != packs.variant())
                .findFirst()
                .orElse(selected.isEmpty() ? PackVariant.OFF : selected.getFirst());
    }

    private static List<String> foreignIds(List<String> ids) {
        return ids.stream().filter(id -> !PackEntry.isOwn(id)).toList();
    }

    public void choose(PackVariant kind, boolean enabled) {
        packs.choose(enabled ? kind : PackVariant.OFF);
        if (enabled) {
            select(Minecraft.getInstance(), PackEntry.idOf(kind));
        } else {
            replaceSelection(Minecraft.getInstance(), Stream.empty());
        }
    }

    public void tick(Minecraft minecraft) {
        if (Game.isLoading()) {
            return;
        }
        packs.tick();
        toast.update(packs);
        if (minecraft.level != null) {
            return;
        }
        if (packs.isEnabled()) {
            select(minecraft, PackEntry.idOf(packs.variant()));
        }
        boolean connecting = minecraft.getConnection() != null || Game.screen() instanceof ConnectScreen;
        if (!connecting && packs.isReloadNeeded()) {
            packs.markReloadRequested();
            minecraft.reloadResourcePacks();
        }
    }

    private static void select(Minecraft minecraft, String id) {
        PackRepository repository = minecraft.getResourcePackRepository();
        if (repository.getSelectedIds().contains(id)) {
            return;
        }
        if (!repository.isAvailable(id)) {
            repository.reload();
        }
        if (repository.isAvailable(id)) {
            replaceSelection(minecraft, Stream.of(id));
        }
    }

    private static void replaceSelection(Minecraft minecraft, Stream<String> ownIds) {
        PackRepository repository = minecraft.getResourcePackRepository();
        List<String> own = ownIds.toList();
        repository.setSelected(Stream.concat(
                foreignIds(List.copyOf(repository.getSelectedIds())).stream(), own.stream()).toList());
        minecraft.options.resourcePacks.removeIf(PackEntry::isOwn);
        minecraft.options.resourcePacks.addAll(own);
        minecraft.options.save();
    }

    public boolean isLoaded(ClientboundResourcePackPushPacket packet) {
        return packs.isServerPackLoaded(packet.id().toString(), packet.url(), packet.hash());
    }
}
