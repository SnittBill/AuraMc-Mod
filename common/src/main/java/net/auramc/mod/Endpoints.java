package net.auramc.mod;

public final class Endpoints {

    public static final String DOMAIN = "aura-game.pro";

    public static final String SERVER = System.getProperty("auramc.server", "play." + DOMAIN);

    public static final String PACK_CATALOG = System.getProperty("auramc.packs", "https://aura-game.pro/rp/mod.json");

    public static final String LATEST_RELEASE = System.getProperty("auramc.releases",
            "https://api.github.com/repos/SnittBill/AuraMc-Mod/releases/latest");

    public static final String RELEASE_FILES = System.getProperty("auramc.releaseFiles",
            "https://github.com/SnittBill/AuraMc-Mod/releases/download/");

    private Endpoints() {
    }
}
