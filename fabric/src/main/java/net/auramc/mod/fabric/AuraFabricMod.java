package net.auramc.mod.fabric;

import net.auramc.mod.AuraMc;
import net.auramc.mod.client.AuraClient;
import net.auramc.mod.client.ModEnvironment;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

public final class AuraFabricMod implements ClientModInitializer {

    private static final String RELEASE_FILE = AuraMc.MOD_ID + ":release_file";

    @Override
    public void onInitializeClient() {
        FabricLoader loader = FabricLoader.getInstance();
        ModContainer mod = loader.getModContainer(AuraMc.MOD_ID).orElseThrow();
        AuraClient.start(new ModEnvironment(loader.getGameDir(), mod.getOrigin().getPaths().getFirst(),
                mod.getMetadata().getVersion().getFriendlyString(),
                mod.getMetadata().getCustomValue(RELEASE_FILE).getAsString(), loader.isModLoaded("sodium")));
    }
}
