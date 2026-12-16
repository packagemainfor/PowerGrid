package org.patryk3211.powergrid.electricity.fan;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.PonderRenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.compat.render.OldStyleBlockEntityRenderer;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

public class ElectricFanRenderer extends OldStyleBlockEntityRenderer<ElectricFanBlockEntity> {
    public ElectricFanRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void render(ElectricFanBlockEntity be, float partialTicks, PoseStack ms, OldStyleBufferSource buffer, int light, int overlay) {
        var direction = be.getBlockState().getValue(FACING);
        var vb = buffer.getBuffer(PonderRenderTypes.getEntityBlockCutout());

        var fan = CachedBuffers.partialFacing(ModdedPartialModels.FAN_PROPELLER, be.getBlockState(), direction.getOpposite());

        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float speed = be.getSpeed() * 5;
        if (speed > 0)
            speed = Mth.clamp(speed, 80, 64 * 20);
        if (speed < 0)
            speed = Mth.clamp(speed, -64 * 20, -80);
        float angle = (time * speed * 3 / 10f) % 360;
        angle = angle / 180f * (float) Math.PI;

        fan
                .light(light)
                .rotateCentered(angle, Direction.get(Direction.AxisDirection.POSITIVE, direction.getAxis()));
        buffer.defer(fan, ms.last(), PonderRenderTypes.getEntityBlockCutout());
    }
}
