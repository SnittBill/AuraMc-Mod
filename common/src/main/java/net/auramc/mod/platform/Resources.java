package net.auramc.mod.platform;

import net.auramc.mod.draw.Image;

import java.util.Optional;

public interface Resources {

    Optional<byte[]> read(String id);

    Image decode(byte[] png);
}
