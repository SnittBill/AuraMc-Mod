package net.auramc.mod.fabric.render.text;

import net.auramc.mod.frame.GlyphRun;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.function.Function;

public record StyledRun(GlyphRun run, Style style) {

    public static StyledRun of(GlyphRun run) {
        Style style = Style.EMPTY;
        if (!run.font().equals(GlyphRun.DEFAULT_FONT)) {
            style = style.withFont(new FontDescription.Resource(Identifier.parse(run.font())));
        }
        if (run.shadow() != GlyphRun.UNSET) {
            style = style.withShadowColor(run.shadow());
        }
        if (run.has(GlyphRun.BOLD)) {
            style = style.withBold(true);
        }
        if (run.has(GlyphRun.ITALIC)) {
            style = style.withItalic(true);
        }
        if (run.has(GlyphRun.UNDERLINED)) {
            style = style.withUnderlined(true);
        }
        if (run.has(GlyphRun.STRIKETHROUGH)) {
            style = style.withStrikethrough(true);
        }
        if (run.has(GlyphRun.OBFUSCATED)) {
            style = style.withObfuscated(true);
        }
        return new StyledRun(run, style);
    }

    public static Component join(List<StyledRun> runs, Function<StyledRun, Component> component) {
        MutableComponent joined = Component.empty();
        runs.forEach(run -> joined.append(component.apply(run)));
        return joined;
    }

    public String font() {
        return run.font();
    }

    public String text() {
        return run.text();
    }

    public Component component() {
        return colored(run.color());
    }

    public Component componentMovedBy(int dx, int dy) {
        return colored(run.colorMovedBy(dx, dy));
    }

    private Component colored(int color) {
        return Component.literal(run.text()).withStyle(color == GlyphRun.UNSET ? style : style.withColor(color));
    }
}
