package net.auramc.mod.title;

import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Image;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.draw.Texture;
import net.auramc.mod.draw.TextureArea;
import net.auramc.mod.platform.Textures;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class TitleBackground {

    private static final String[] SHOTS = {"raid", "jawas", "corvette"};
    private static final double SHOT_WIDTH = 2560;
    private static final double SHOT_HEIGHT = 1440;
    private static final double SHOT_SECONDS = 22;
    private static final double FADE_IN_SECONDS = 0.7;
    private static final double CROSSFADE_SECONDS = 1.6;
    private static final double PARALLAX_EASING = 5;
    private static final double NARROW_WINDOW = 1.08;
    private static final int RETIREMENT_FRAMES = 3;
    private static final int SHADE_WIDTH = 960;
    private static final int SHADE_HEIGHT = 270;
    private static final double SHADE_NOISE = 2.4;
    private static final int OPAQUE = 0xFF000000;

    private final TitlePictures pictures;
    private final Textures textures;
    private final List<TitlePicture> retired = new ArrayList<>();
    private int retiredFrames;
    private int shot;
    private TitlePicture current;
    private TitlePicture next;
    private Texture shade;
    private double parallaxX;
    private double parallaxY;

    TitleBackground(TitlePictures pictures, Textures textures, int launches) {
        this.pictures = pictures;
        this.textures = textures;
        shot = Math.floorMod(launches, SHOTS.length);
    }

    void draw(TitleFrame frame, double pointerX, double pointerY) {
        Painter painter = frame.painter();
        painter.fill(0, 0, painter.width(), painter.height(), OPAQUE | TitleStyle.INK);
        moveParallax(frame, pointerX, pointerY);
        if (current == null) {
            current = loadShot(shot);
        }
        if (current.isShown(frame.time())) {
            drawShots(frame);
        }
        if (shade == null) {
            shade = textures.create(createShade(), true);
        }
        painter.image(shade, 0, 0, painter.width(), painter.height(), TextureArea.FULL, Colors.OPAQUE_WHITE);
        releaseRetired();
    }

    private TitlePicture loadShot(int index) {
        return new TitlePicture(pictures.load(SHOTS[index], true));
    }

    private void moveParallax(TitleFrame frame, double pointerX, double pointerY) {
        double easing = 1 - Math.exp(-frame.step() * PARALLAX_EASING);
        parallaxX += (parallaxTarget(pointerX, frame.painter().width()) - parallaxX) * easing;
        parallaxY += (parallaxTarget(pointerY, frame.painter().height()) - parallaxY) * easing;
    }

    private static double parallaxTarget(double pointer, double size) {
        return pointer < 0 ? 0 : Math.clamp(pointer / size * 2 - 1, -1.0, 1.0);
    }

    private void drawShots(TitleFrame frame) {
        double age = current.age(frame.time());
        int following = (shot + 1) % SHOTS.length;
        if (age > SHOT_SECONDS && next == null) {
            next = loadShot(following);
        }
        drawShot(frame, current, age / FADE_IN_SECONDS);
        if (next == null || !next.isShown(frame.time())) {
            return;
        }
        double crossfade = next.age(frame.time()) / CROSSFADE_SECONDS;
        drawShot(frame, next, crossfade);
        if (crossfade > 1) {
            retired.add(current);
            retiredFrames = 0;
            current = next;
            next = null;
            shot = following;
        }
    }

    private void drawShot(TitleFrame frame, TitlePicture picture, double opacity) {
        Painter painter = frame.painter();
        double approach = Math.min(1, picture.age(frame.time()) / (SHOT_SECONDS + 8));
        double scale = Math.max(painter.width() / SHOT_WIDTH, painter.height() / SHOT_HEIGHT) * (1.035 + 0.02 * approach);
        double width = SHOT_WIDTH * scale;
        double height = SHOT_HEIGHT * scale;
        boolean narrow = width > painter.width() * NARROW_WINDOW;
        double alignX = narrow ? 0.72 + 0.03 * parallaxX : 0.5 + 0.22 * parallaxX;
        double alignY = 0.5 + 0.30 * parallaxY;
        painter.image(picture.texture(), (painter.width() - width) * alignX, (painter.height() - height) * alignY,
                width, height, TextureArea.FULL, Colors.whiteWithOpacity(opacity));
    }

    private static Image createShade() {
        int[] pixels = new int[SHADE_WIDTH * SHADE_HEIGHT];
        Random noise = new Random(1);
        for (int x = 0; x < SHADE_WIDTH; x++) {
            double position = x / (SHADE_WIDTH - 1.0);
            double strength = Math.clamp(1 - (position - 0.06) / 0.40, 0.0, 1.0);
            double opacity = 255 * 0.90 * Math.pow(strength, 1.35);
            for (int y = 0; y < SHADE_HEIGHT; y++) {
                double noisy = opacity <= 0 ? 0 : opacity + SHADE_NOISE * (noise.nextDouble() - 0.5) + 0.5;
                pixels[y * SHADE_WIDTH + x] = (int) Math.clamp(noisy, 0.0, 255.0) << 24 | TitleStyle.INK;
            }
        }
        return new Image(SHADE_WIDTH, SHADE_HEIGHT, pixels);
    }

    private void releaseRetired() {
        if (!retired.isEmpty() && ++retiredFrames > RETIREMENT_FRAMES) {
            retired.forEach(TitlePicture::close);
            retired.clear();
        }
    }

    void close() {
        if (current != null) {
            retired.add(current);
        }
        if (next != null) {
            retired.add(next);
        }
        retired.forEach(TitlePicture::close);
        retired.clear();
        if (shade != null) {
            shade.close();
        }
        current = null;
        next = null;
        shade = null;
    }
}
