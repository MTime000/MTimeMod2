package com.particlefix.mixin;

import com.particlefix.ParticleTracker;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
	@Inject(method = "createParticle", at = @At("RETURN"))
	private void particlefix$track(ParticleOptions options, double x, double y, double z,
			double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
		Particle p = cir.getReturnValue();
		if (p != null) ParticleTracker.add(options, p);
	}
}
