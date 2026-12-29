package net.auramc.mod.client.render.hud;

import net.auramc.mod.client.render.text.StyledRun;

import java.util.Optional;

record AbilitySlot(int slot, boolean selected, double centerX, int bottomOffset) {

    private static final int GLYPH_ORIGIN = 0xE400;
    private static final int GLYPH_COUNT = 24;
    private static final int SLOT_MASK = 7;
    private static final int STATE_SHIFT = 3;
    private static final int STATE_SELECTED = 2;
    private static final double GLYPH_CENTER = 4.5;
    private static final int BOTTOM_OFFSET = 20;

    private static final int JETPACK_SLOT = 6;
    private static final int JETPACK_CENTER = 11;
    private static final int JETPACK_BOTTOM_OFFSET = 33;
    private static final int JETPACK_WITH_RUNE_BOTTOM_OFFSET = 46;

    static boolean isSlotMarker(StyledRun run) {
        return run.font().equals(HudFonts.ABILITY_SLOT) && !run.text().isEmpty() && isMarkerCode(code(run));
    }

    private static boolean isMarkerCode(int code) {
        return code > 0 && code < GLYPH_COUNT;
    }

    private static int code(StyledRun run) {
        return run.text().charAt(0) - GLYPH_ORIGIN;
    }

    static Optional<AbilitySlot> read(StyledRun run, int x) {
        if (!isSlotMarker(run)) {
            return Optional.empty();
        }
        int code = code(run);
        return Optional.of(new AbilitySlot((code & SLOT_MASK) - 1, code >> STATE_SHIFT == STATE_SELECTED,
                x + GLYPH_CENTER, BOTTOM_OFFSET));
    }

    static AbilitySlot jetpack(int x, boolean aboveRune) {
        return new AbilitySlot(JETPACK_SLOT, false, x + JETPACK_CENTER,
                aboveRune ? JETPACK_WITH_RUNE_BOTTOM_OFFSET : JETPACK_BOTTOM_OFFSET);
    }
}
