package net.auramc.mod.client.render.hud;

import net.auramc.mod.client.render.text.StyledRun;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

record HudMeasurement(List<PanelGlyphs> panel, @Nullable PanelGlyphs panelFrame, List<AbilitySlot> slots, int lineWidth) {

    static HudMeasurement measure(List<StyledRun> runs, Font font) {
        List<PanelGlyphs> panel = new ArrayList<>();
        List<AbilitySlot> slots = new ArrayList<>();
        PanelGlyphs panelFrame = null;
        Integer jetpackX = null;
        boolean runeShown = false;
        int x = 0;
        for (StyledRun run : runs) {
            Component component = run.component();
            int width = font.width(component);
            if (run.font().startsWith(HudFonts.LEVEL_PANEL_PREFIX)) {
                Optional<PanelGlyphs> glyphs = PanelGlyphs.measure(component, x, width, font);
                glyphs.ifPresent(panel::add);
                if (glyphs.isPresent() && run.font().endsWith(HudFonts.LEVEL_PANEL_FRAME_SUFFIX)) {
                    panelFrame = glyphs.get();
                }
            } else if (isShown(run, HudFonts.JETPACK)) {
                jetpackX = x;
            } else if (isShown(run, HudFonts.RUNE)) {
                runeShown = true;
            } else {
                AbilitySlot.read(run, x).ifPresent(slots::add);
            }
            x += width;
        }
        if (jetpackX != null) {
            slots.add(AbilitySlot.jetpack(jetpackX, runeShown));
        }
        panel.sort(Comparator.comparingInt(PanelGlyphs::layer));
        return new HudMeasurement(panel, panelFrame, slots, x);
    }

    private static boolean isShown(StyledRun run, String font) {
        return run.font().equals(font) && !run.text().isBlank();
    }

    List<Integer> slotNumbers() {
        return slots.stream().map(AbilitySlot::slot).toList();
    }
}
