package net.auramc.mod.fabric;

import net.fabricmc.api.ClientModInitializer;

public final class AuraClientEntrypoint implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AuraClient.get().start();
    }
}
