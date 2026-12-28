package net.auramc.mod.pack;

import com.google.gson.annotations.SerializedName;

import java.util.Locale;

public enum PackVariant {

    @SerializedName("3d")
    SOLID("3d"),

    @SerializedName("2d")
    FLAT("2d"),

    @SerializedName("off")
    OFF("off");

    private final String key;

    PackVariant(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }

    public String title() {
        return key.toUpperCase(Locale.ROOT);
    }
}
