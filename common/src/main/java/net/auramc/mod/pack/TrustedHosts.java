package net.auramc.mod.pack;

import net.auramc.mod.Endpoints;

import java.net.URI;
import java.util.Set;

final class TrustedHosts {

    private static final String DOMAIN = "aura-game.pro";
    private static final String LOOPBACK = "127.0.0.1";
    private static final Set<String> SCHEMES = Set.of("https", "http");

    private TrustedHosts() {
    }

    static boolean isTrusted(String url) {
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            if (host == null || uri.getUserInfo() != null || !SCHEMES.contains(uri.getScheme())) {
                return false;
            }
            return host.equals(DOMAIN) || host.endsWith("." + DOMAIN) || host.equals(LOOPBACK) && isLocalCatalog();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static boolean isLocalCatalog() {
        return LOOPBACK.equals(URI.create(Endpoints.PACK_CATALOG).getHost());
    }
}
