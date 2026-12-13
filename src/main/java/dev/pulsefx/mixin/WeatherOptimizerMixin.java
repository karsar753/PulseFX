
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.render.WorldRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class WeatherOptimizerMixin {

    @Inject(
            method = "renderWeather",
            at = @At("HEAD"),
            cancellable = true
    )
    private void pulsefx$optimizeWeather(CallbackInfo ci) {
        boolean enabled = FeatureManager.find("Weather Optimizer")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (enabled) {
            ci.cancel();
        }
    }
}
