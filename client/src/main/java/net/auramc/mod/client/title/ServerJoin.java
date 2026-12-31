package net.auramc.mod.client.title;

import net.auramc.mod.AuraMc;
import net.auramc.mod.Endpoints;
import net.auramc.mod.pack.TrustedHosts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

final class ServerJoin {

    private ServerJoin() {
    }

    static void start(Screen parent, String address) {
        ServerAddress target = ServerAddress.parseString(address);
        ConnectScreen.startConnecting(parent, Minecraft.getInstance(), target, describe(address, target), false, null);
    }

    private static ServerData describe(String address, ServerAddress target) {
        if (!address.equals(Endpoints.SERVER) && !TrustedHosts.isNetworkHost(target.getHost())) {
            return new ServerData(address, address, ServerData.Type.OTHER);
        }
        ServerData server = new ServerData(AuraMc.NETWORK_NAME, address, ServerData.Type.OTHER);
        server.setResourcePackStatus(ServerData.ServerPackStatus.ENABLED);
        return server;
    }
}
