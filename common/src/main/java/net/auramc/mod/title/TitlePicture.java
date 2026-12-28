package net.auramc.mod.title;

import net.auramc.mod.draw.Texture;

import java.util.concurrent.CompletableFuture;

final class TitlePicture {

    private final CompletableFuture<TitlePictures.PendingTexture> loading;
    private Texture texture;
    private double shownAt;

    TitlePicture(CompletableFuture<TitlePictures.PendingTexture> loading) {
        this.loading = loading;
    }

    boolean isShown(double time) {
        if (texture == null && loading.isDone() && !loading.isCompletedExceptionally()) {
            texture = loading.join().upload();
            shownAt = time;
        }
        return texture != null;
    }

    Texture texture() {
        return texture;
    }

    double age(double time) {
        return time - shownAt;
    }

    void close() {
        if (texture != null) {
            texture.close();
        } else {
            loading.thenAccept(TitlePictures.PendingTexture::discard);
        }
    }
}
