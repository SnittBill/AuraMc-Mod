package net.auramc.mod.client.title;

import net.auramc.mod.AuraMc;
import net.auramc.mod.Endpoints;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

final class AuraServer {

    private AuraServer() {
    }

    static void join(Screen parent) {
        ServerData server = new ServerData(AuraMc.NETWORK_NAME, Endpoints.SERVER, ServerData.Type.OTHER);
        server.setResourcePackStatus(ServerData.ServerPackStatus.ENABLED);
        ConnectScreen.startConnecting(parent, Minecraft.getInstance(), ServerAddress.parseString(Endpoints.SERVER),
                server, false, null);
    }
}
