package net.auramc.mod.fabric.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;

@FunctionalInterface
interface RenderedModel {

    int FULL_BRIGHT = 0xF000F0;

    void submit(PoseStack poses, SubmitNodeCollector collector);
}
