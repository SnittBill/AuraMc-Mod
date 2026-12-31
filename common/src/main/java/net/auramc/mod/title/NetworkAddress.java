package net.auramc.mod.title;

import net.auramc.mod.Endpoints;

enum NetworkAddress {
    NEAREST("play", "АВТО", TitleButton.NEAREST_ADDRESS),
    EUROPE("eu", "ЕВРОПА", TitleButton.EUROPE_ADDRESS),
    RUSSIA("ru", "РОССИЯ", TitleButton.RUSSIA_ADDRESS);

    private final String subdomain;
    private final String region;
    private final TitleButton button;

    NetworkAddress(String subdomain, String region, TitleButton button) {
        this.subdomain = subdomain;
        this.region = region;
        this.button = button;
    }

    String address() {
        return subdomain + "." + Endpoints.DOMAIN;
    }

    String region() {
        return region;
    }

    TitleButton button() {
        return button;
    }
}
