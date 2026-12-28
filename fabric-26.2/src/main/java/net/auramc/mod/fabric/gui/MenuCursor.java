package net.auramc.mod.fabric.gui;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.cursor.CursorType;
import net.auramc.mod.AuraMc;
import net.auramc.mod.fabric.mixin.gui.CursorTypeAccessor;
import net.auramc.mod.fabric.platform.ResourceState;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Optional;

public final class MenuCursor {

    private static final Identifier IMAGE = Identifier.fromNamespaceAndPath("jc_lui", "textures/ui/cursor.png");
    private static final double CANVAS_PIXELS_PER_DOT = 2;
    private static final long NO_HANDLE = 0;

    private final ResourceState resources;
    private @Nullable CursorType cursor;
    private long handle = NO_HANDLE;
    private int zoom;
    private int generation;

    public MenuCursor(ResourceState resources) {
        this.resources = resources;
    }

    CursorType forScale(double canvasScale) {
        int wantedZoom = Math.max(1, (int) Math.round(CANVAS_PIXELS_PER_DOT * canvasScale));
        if (cursor == null || wantedZoom != zoom || generation != resources.generation()) {
            long previousHandle = handle;
            zoom = wantedZoom;
            generation = resources.generation();
            cursor = create();
            if (previousHandle != NO_HANDLE) {
                GLFW.glfwDestroyCursor(previousHandle);
            }
        }
        return cursor;
    }

    private CursorType create() {
        handle = NO_HANDLE;
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(IMAGE);
        if (resource.isEmpty()) {
            return CursorType.DEFAULT;
        }
        try (InputStream in = resource.get().open(); NativeImage image = NativeImage.read(in)) {
            handle = createHandle(image);
        } catch (IOException e) {
            AuraMc.LOGGER.warn("Menu cursor is not readable", e);
        }
        return handle == NO_HANDLE ? CursorType.DEFAULT : CursorTypeAccessor.auramc$create(AuraMc.MOD_ID, handle);
    }

    private long createHandle(NativeImage image) {
        int width = image.getWidth() * zoom;
        int height = image.getHeight() * zoom;
        ByteBuffer pixels = MemoryUtil.memAlloc(width * height * Integer.BYTES);
        try (GLFWImage cursorImage = GLFWImage.malloc()) {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int argb = image.getPixel(x / zoom, y / zoom);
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
