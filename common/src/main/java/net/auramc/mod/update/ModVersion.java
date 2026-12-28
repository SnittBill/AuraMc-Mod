package net.auramc.mod.update;

import java.util.Comparator;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record ModVersion(int major, int minor, int patch) implements Comparable<ModVersion> {

    private static final Pattern FORMAT = Pattern.compile("v?(\\d{1,6})\\.(\\d{1,6})\\.(\\d{1,6})");
    private static final Comparator<ModVersion> ORDER = Comparator.comparingInt(ModVersion::major)
            .thenComparingInt(ModVersion::minor)
            .thenComparingInt(ModVersion::patch);

    public static Optional<ModVersion> parse(String text) {
        Matcher matcher = FORMAT.matcher(text);
        if (!matcher.matches()) {
            return Optional.empty();
        }
        return Optional.of(new ModVersion(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)),
                Integer.parseInt(matcher.group(3))));
    }

    public boolean isNewerThan(ModVersion other) {
        return compareTo(other) > 0;
    }

    @Override
    public int compareTo(ModVersion other) {
        return ORDER.compare(this, other);
    }

    @Override
    public String toString() {
        return major + "." + minor + "." + patch;
    }
}
