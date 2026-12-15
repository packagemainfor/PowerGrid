package org.patryk3211.powergrid.compat.render;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;

public class OldStyleBlockEntityRenderState extends BlockEntityRenderState {
    public BlockEntity blockEntity;
    public float partialTick;
    public OldStyleBufferSource buffers;
}
