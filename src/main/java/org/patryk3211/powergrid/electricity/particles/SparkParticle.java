package org.patryk3211.powergrid.electricity.particles;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public class SparkParticle extends SingleQuadParticle {
    protected SparkParticle(SparkParticleData data, ClientLevel world, double x, double y, double z, double vX, double vY, double vZ, SpriteSet sprites) {
        super(world, x, y, z, vX, vY, vZ, sprites.get(world.getRandom()));
        setSpriteFromAge(sprites);
        xd = vX;
        yd = vY;
        zd = vZ;

        var r = world.getRandom();
        var color = r.nextFloat() * 0.3f + 0.3f;
        bCol = color;
        rCol = 1;
        gCol = 1;

        gravity = data.getGravity() ? 3.0f : 0;
        friction = 0.97f;
        lifetime = data.getLife() < 0 ? r.nextInt(20) + 40 : data.getLife();
        quadSize = r.nextFloat() * 0.1f + 0.1f;
        hasPhysics = data.getCollision();
    }

    @Override
    protected int getLightCoords(float tint) {
        return net.minecraft.util.LightCoordsUtil.FULL_BRIGHT;
    }

    @Override
    protected Layer getLayer() {
        return Layer.OPAQUE;
    }

    public static class Factory implements ParticleProvider<SparkParticleData> {
        private final SpriteSet sprites;

        public Factory(SpriteSet sprites) {
            this.sprites = sprites;
        }

        public SingleQuadParticle createParticle(SparkParticleData data, ClientLevel world, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new SparkParticle(data, world, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
