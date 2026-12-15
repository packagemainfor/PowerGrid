package org.patryk3211.powergrid.mixin.client;

import net.minecraft.client.particle.ParticleResources;
import org.patryk3211.powergrid.collections.ModdedParticles;
import org.patryk3211.powergrid.electricity.electromagnet.MagnetizationParticle;
import org.patryk3211.powergrid.electricity.particles.SparkParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Registers the PowerGrid particle providers next to the vanilla ones. ParticleResources keeps
 * its provider map private with no Fabric registration hook, so a mixin is the only entry point.
 */
@Mixin(ParticleResources.class)
public class ParticleResourcesMixin {
    @Inject(method = "registerProviders", at = @At("RETURN"))
    private void powergrid$registerProviders(CallbackInfo ci) {
        if (net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.getKey(ModdedParticles.MAGNETIZATION) == null)
            return;
        var resources = (ParticleResources) (Object) this;
        resources.register(ModdedParticles.MAGNETIZATION, MagnetizationParticle.Factory::new);
        resources.register(ModdedParticles.CUBE_SPARK, SparkParticle.Factory::new);
        resources.register(ModdedParticles.ZAP, sprites -> new org.patryk3211.powergrid.electricity.particles.ZapParticle.Factory());
    }
}
