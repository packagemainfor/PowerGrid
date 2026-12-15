package org.patryk3211.powergrid.mixin.client;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import org.patryk3211.powergrid.electricity.particles.ZapParticleGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "createParticleGroup", at = @At("HEAD"), cancellable = true)
    private void powergrid$createParticleGroup(ParticleRenderType type, CallbackInfoReturnable<ParticleGroup<?>> cir) {
        if (type == ZapParticleGroup.SHEET)
            cir.setReturnValue(new ZapParticleGroup((ParticleEngine) (Object) this));
    }
}
