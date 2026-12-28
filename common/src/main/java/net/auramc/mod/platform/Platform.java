package net.auramc.mod.platform;

import net.auramc.mod.frame.FrameFactory;

public interface Platform {

    ServerConnection connection();

    Screens screens();

    FrameFactory frames();

    Resources resources();

    Textures textures();

    WorldView world();

    void showMessage(String message);

    void runInBackground(Runnable task);
}
