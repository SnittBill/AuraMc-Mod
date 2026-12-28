package net.auramc.mod.pack;

import java.util.Map;
import java.util.Optional;

final class ServerPacks {

    static final String LOBBY = "lobby";

    private static final String SOLID = PackVariant.SOLID.key();
    private static final String FLAT = PackVariant.FLAT.key();

    private static final Map<String, String> SET_BY_PACK_ID = Map.of(
            "d69238f2-b7ce-30b0-8262-17cd9490f29d", LOBBY,
            "9e901af2-2f94-4647-a9d8-74a3efaeca62", FLAT,
            "5b8b34f6-a12d-3528-bf43-023b8ec37810", SOLID,
            "ba317f3d-a7ad-31e4-9df1-fe046aee5109", SOLID,
            "81cf7ef9-6ba4-3232-ad28-47ccf2c10c47", SOLID,
            "bb6763fe-3a4c-4aeb-bb33-ef256e60e67d", SOLID,
            "d568f1a2-c683-41d9-b02e-1fb645e2f17e", SOLID,
            "651fd063-130e-4817-8203-54a4115f1557", SOLID);

    private ServerPacks() {
    }

    static Optional<String> setOf(String packId) {
        return Optional.ofNullable(SET_BY_PACK_ID.get(packId));
    }

    static Optional<PackVariant> variantOf(String set) {
        if (SOLID.equals(set)) {
            return Optional.of(PackVariant.SOLID);
        }
        return FLAT.equals(set) ? Optional.of(PackVariant.FLAT) : Optional.empty();
    }
}
