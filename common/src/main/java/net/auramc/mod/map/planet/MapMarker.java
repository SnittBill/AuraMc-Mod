package net.auramc.mod.map.planet;

import net.auramc.mod.draw.Area;
import net.auramc.mod.frame.Frame;
import net.auramc.mod.frame.FrameReader;
import net.auramc.mod.protocol.PacketReader;

import java.util.List;

record MapMarker(String id, double x, double z, int flags, Area hitArea,
                 Frame base, Frame hovered, Frame tooltip, Frame overview, List<Frame> edgeArrows) {

    private static final int FLAG_BOBBING = 1;
    private static final int FLAG_PULSING = 1 << 1;
    private static final int FLAG_SELF = 1 << 2;
    private static final int DIRECTIONS = 8;

    static MapMarker read(PacketReader in, FrameReader frames) {
        return new MapMarker(in.readString(), in.readFloat(), in.readFloat(), in.readUnsignedByte(),
                Area.ofSize(in.readFloat(), in.readFloat(), in.readFloat(), in.readFloat()),
                frames.readOptional(in), frames.readOptional(in), frames.readOptional(in), frames.readOptional(in),
                in.readList(frames::read));
    }

    boolean isBobbing() {
        return (flags & FLAG_BOBBING) != 0;
    }

    boolean isPulsing() {
        return (flags & FLAG_PULSING) != 0;
    }

    boolean isSelf() {
        return (flags & FLAG_SELF) != 0;
    }

    boolean hasEdgeArrows() {
        return edgeArrows.size() == DIRECTIONS;
    }

    boolean isHit(double dx, double dy) {
        return hitArea.contains(dx, dy);
    }

    Frame frame(boolean isHovered, boolean pulse, boolean isOverview) {
        if (isPulsing()) {
            return pulse && hovered != null ? hovered : base;
        }
        if (isHovered && hovered != null) {
            return hovered;
        }
        return isOverview && overview != null ? overview : base;
    }
}
