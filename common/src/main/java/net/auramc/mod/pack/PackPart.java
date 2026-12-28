package net.auramc.mod.pack;

import java.util.regex.Pattern;

public record PackPart(String id, String url, String sha1, long size) {

    static final long MAX_SIZE = 600L << 20;

    private static final Pattern SHA_1 = Pattern.compile("[0-9a-f]{40}");
    private static final Pattern NAME_SUFFIX = Pattern.compile("[-_].*");

    boolean isValid() {
        return id != null && url != null && sha1 != null && SHA_1.matcher(sha1).matches()
                && size >= 0 && size <= MAX_SIZE && TrustedHosts.isTrusted(url);
    }

    boolean hasKnownSize() {
        return size > 0;
    }

    String family() {
        String fileName = url.substring(url.lastIndexOf('/') + 1);
        if (fileName.startsWith("j2test-")) {
            return "j2";
        }
        return fileName.startsWith("jc_") ? "jc" : NAME_SUFFIX.matcher(fileName).replaceAll("");
    }
}
