package org.patryk3211.powergrid.electricity.particles;

import com.zurrtum.create.client.infrastructure.particle.CubeParticleGroup;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;

public class ZapParticleGroup extends ParticleGroup<ZapParticle> {
    public static final ParticleRenderType SHEET = new ParticleRenderType("powergrid:zap", "ZAP");
    public static final net.minecraft.client.particle.SingleQuadParticle.Layer LAYER = CubeParticleGroup.RENDER_TYPE;

    private final ZapRenderState renderState = new ZapRenderState();

    public ZapParticleGroup(ParticleEngine engine) {
        super(engine);
    }

    @Override
    public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float tickProgress) {
        renderState.clear();
        for (ZapParticle particle : particles)
            particle.extract(renderState, camera, tickProgress);
        return renderState;
    }
}
