
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public abstract class ParticleOptimizerMixin {

    @Unique
    private int pulsefx$particleCounter;

    @Inject(
            method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void pulsefx$optimizeParticles(
            ParticleEffect effect,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ,
            CallbackInfoReturnable<Particle> cir
    ) {
        boolean enabled = FeatureManager.find("Particle Optimizer")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (!enabled) {
            return;
        }

        pulsefx$particleCounter++;

        if ((pulsefx$particleCounter & 1) == 0) {
            cir.setReturnValue(null);
        }
    }
}
