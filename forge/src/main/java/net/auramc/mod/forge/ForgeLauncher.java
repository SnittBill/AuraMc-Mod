package net.auramc.mod.forge;

import net.auramc.mod.client.AuraClient;
import net.auramc.mod.client.ModEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.forgespi.language.IModInfo;

final class ForgeLauncher {

    private static final String RELEASE_FILE = "release_file";
    private static final boolean SODIUM_LOADED = false;

    private ForgeLauncher() {
    }

    static void launch(IModInfo mod) {
        AuraClient.start(new ModEnvironment(FMLPaths.GAMEDIR.get(), mod.getOwningFile().getFile().getFilePath(),
                mod.getVersion().toString(), (String) mod.getModProperties().get(RELEASE_FILE), SODIUM_LOADED));
    }
}
