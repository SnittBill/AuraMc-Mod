package net.auramc.mod.fabric.render;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.auramc.mod.fabric.platform.ResourceState;
import net.auramc.mod.fabric.render.hud.HudParts;
import net.auramc.mod.fabric.render.text.StyledRun;
import net.auramc.mod.frame.Frame;
import net.auramc.mod.frame.FrameFactory;
import net.auramc.mod.frame.GlyphFrame;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.RegistryOps;

import java.util.List;

public final class MinecraftFrames implements FrameFactory {

    private final ResourceState resources;

    public MinecraftFrames(ResourceState resources) {
        this.resources = resources;
    }

    @Override
    public Frame fromGlyphs(GlyphFrame glyphs) {
        List<StyledRun> runs = glyphs.runs().stream().map(StyledRun::of).toList();
        return new GlyphTextFrame(runs, HudParts.find(runs, resources).orElse(null), resources);
    }

    @Override
    public Frame fromJson(String json) {
        RegistryOps<JsonElement> ops = Minecraft.getInstance().player.registryAccess()
                .createSerializationContext(JsonOps.INSTANCE);
        return new JsonTextFrame(ComponentSerialization.CODEC.parse(ops, JsonParser.parseString(json))
                .getOrThrow(IllegalArgumentException::new), resources);
    }

    @Override
    public boolean hasFonts(Frame frame) {
        return ((ClientFrame) frame).hasFonts();
    }
}
