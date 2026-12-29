package net.auramc.mod.client.gui;

import com.mojang.blaze3d.platform.NativeImage;
import net.auramc.mod.AuraMc;
import net.auramc.mod.client.adapter.GameResources;
import net.auramc.mod.client.adapter.GuiCanvas;
import net.auramc.mod.client.adapter.Pixels;
import net.auramc.mod.client.adapter.WindowCursor;
import net.auramc.mod.client.platform.ResourceState;
import net.minecraft.server.packs.resources.Resource;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

public final class MenuCursor {

    private static final String IMAGE = "jc_lui:textures/ui/cursor.png";
    private static final double CANVAS_PIXELS_PER_DOT = 2;
    private static final long NO_HANDLE = 0;

    private final WindowCursor window = new WindowCursor();
    private final ResourceState resources;
    private long handle = NO_HANDLE;
    private int zoom;
    private int generation;

    public MenuCursor(ResourceState resources) {
        this.resources = resources;
    }

    void show(GuiCanvas canvas, double canvasScale) {
        int wantedZoom = Math.max(1, (int) Math.round(CANVAS_PIXELS_PER_DOT * canvasScale));
        if (wantedZoom == zoom && generation == resources.generation()) {
            window.show(canvas, handle);
            return;
        }
        long previous = handle;
        zoom = wantedZoom;
        generation = resources.generation();
        handle = GameResources.find(IMAGE).map(this::create).orElse(NO_HANDLE);
        window.show(canvas, handle);
        if (previous != NO_HANDLE) {
            GLFW.glfwDestroyCursor(previous);
        }
    }

    void hide() {
        window.reset();
    }

    private long create(Resource resource) {
        try (InputStream in = resource.open(); NativeImage image = NativeImage.read(in)) {
            return create(image);
        } catch (IOException e) {
            AuraMc.LOGGER.warn("Menu cursor is not readable", e);
            return NO_HANDLE;
        }
    }

    private long create(NativeImage image) {
        int width = image.getWidth() * zoom;
        int height = image.getHeight() * zoom;
        ByteBuffer pixels = MemoryUtil.memAlloc(width * height * Integer.BYTES);
        try (GLFWImage cursorImage = GLFWImage.malloc()) {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int argb = Pixels.argb(image, x / zoom, y / zoom);
                    pixels.put((byte) (argb >> 16)).put((byte) (argb >> 8)).put((byte) argb).put((byte) (argb >>> 24));
                }
            }
            pixels.flip();
            return GLFW.glfwCreateCursor(cursorImage.set(width, height, pixels), 0, 0);
        } finally {
            MemoryUtil.memFree(pixels);
        }
    }
}
