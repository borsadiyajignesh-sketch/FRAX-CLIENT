package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true, require = 0)
    private void frax$filter(ParticleOptions options, double x, double y, double z, double dx, double dy, double dz,
            CallbackInfoReturnable<Particle> cir) {
        if (Hooks.particleFilterActive()
                && !Hooks.allowParticle(String.valueOf(BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType())))) {
            cir.setReturnValue(null);
        }
    }
}
