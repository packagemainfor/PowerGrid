package org.patryk3211.powergrid.electricity.electromagnet;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class MagnetizationParticle extends SingleQuadParticle {
    private final SpriteSet sprites;
    private final BlockPos controller;
    private boolean triggered;

    protected MagnetizationParticle(MagnetizationParticleData data, ClientLevel world, double x, double y, double z, SpriteSet sprites) {
        super(world, x, y, z, sprites.get(world.getRandom()));
        this.sprites = sprites;
        this.controller = data.getControllerPos();
        this.hasPhysics = false;

        quadSize = Mth.lerp(world.getRandom().nextFloat(), 0.125f, 0.25f);
        lifetime = 20;
        triggered = false;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (age++ >= lifetime) {
            remove();
            return;
        }
        jiggle();
        move(this.xd, this.yd, this.zd);
        quadSize = 0.25f * (1.0f - (float) age / lifetime);
    }

    private void jiggle() {
        xd = (random.nextFloat() - 0.5f) * 0.05f;
        yd = (random.nextFloat() - 0.5f) * 0.05f;
        zd = (random.nextFloat() - 0.5f) * 0.05f;
    }

    @Override
    protected Layer getLayer() {
        return Layer.OPAQUE;
    }

    public static class Factory implements ParticleProvider<MagnetizationParticleData> {
        private final SpriteSet sprites;

        public Factory(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public @Nullable net.minecraft.client.particle.Particle createParticle(MagnetizationParticleData data, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, net.minecraft.util.RandomSource random) {
            return new MagnetizationParticle(data, world, x, y, z, this.sprites);
        }
    }
}
