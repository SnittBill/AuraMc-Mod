package net.auramc.mod.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.auramc.mod.client.adapter.ModelOutput;

@FunctionalInterface
public interface RenderedModel {

    int FULL_BRIGHT = 0xF000F0;

    void submit(PoseStack poses, ModelOutput output);
}
