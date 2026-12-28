package net.auramc.mod.map.planet;

import net.auramc.mod.frame.Frame;

@FunctionalInterface
public interface FrameStamp {

    void draw(Frame frame, int dx, int dy);
}
