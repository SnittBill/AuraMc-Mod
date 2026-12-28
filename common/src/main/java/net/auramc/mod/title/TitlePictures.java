package net.auramc.mod.title;

import net.auramc.mod.draw.Texture;

import java.util.concurrent.CompletableFuture;

@FunctionalInterface
public interface TitlePictures {

    CompletableFuture<PendingTexture> load(String name, boolean smooth);

    interface PendingTexture {

        Texture upload();

        void discard();
    }
}
