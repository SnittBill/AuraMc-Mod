package net.auramc.mod.title;

import net.auramc.mod.AuraMc;
import net.auramc.mod.io.JsonFile;

import java.io.IOException;
import java.nio.file.Path;

public final class AddressHistory {

    private static final String FILE_NAME = "address.json";

    private final JsonFile<SavedAddress> file;
    private String last = "";

    public AddressHistory(Path directory) {
        file = new JsonFile<>(directory.resolve(FILE_NAME), SavedAddress.class);
    }

    public void load() {
        try {
            file.read().filter(saved -> saved.address != null).ifPresent(saved -> last = saved.address);
        } catch (IOException e) {
            AuraMc.LOGGER.warn("Last server address is not readable", e);
        }
    }

    String last() {
        return last;
    }

    void remember(String address) {
        if (address.equals(last)) {
            return;
        }
        last = address;
        try {
            file.write(new SavedAddress(address));
        } catch (IOException e) {
            AuraMc.LOGGER.warn("Last server address is not saved", e);
        }
    }

    private static final class SavedAddress {

        private final String address;

        private SavedAddress(String address) {
            this.address = address;
        }
    }
}
