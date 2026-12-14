package org.patryk3211.powergrid.compat.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public class WireRenderState extends EntityRenderState {
    public final List<WireGeometry.Segment> segments = new ArrayList<>();
    public final List<WireGeometry.CurvedSegment> curvedSegments = new ArrayList<>();
    public Identifier texture;
    public int color;
    public float thickness;
    public float thicknessOffset;
    public int seed;
}
