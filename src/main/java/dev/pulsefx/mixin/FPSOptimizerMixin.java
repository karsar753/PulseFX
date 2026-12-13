
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.MinecraftClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class FPSOptimizerMixin {

    @Unique
    private boolean pulsefx$fpsLimitApplied;

    @Unique
    private int pulsefx$previousFpsLimit;

    @Inject(
            method = "tick",
            at = @At("HEAD")
    )
    private void pulsefx$optimizeFps(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;

        boolean enabled = FeatureManager.find("FPS Optimizer")
                .map(feature -> feature.enabled())
                .orElse(false);

        int currentLimit = client.options.getMaxFps().getValue();

        if (enabled) {
            if (!pulsefx$fpsLimitApplied) {
                if (currentLimit > 60) {
                    pulsefx$previousFpsLimit = currentLimit;
                    client.options.getMaxFps().setValue(60);
                    pulsefx$fpsLimitApplied = true;
                }
            } else if (currentLimit > 60) {
                client.options.getMaxFps().setValue(60);
            }
        } else if (pulsefx$fpsLimitApplied) {
            client.options.getMaxFps().setValue(
                    pulsefx$previousFpsLimit
            );

            pulsefx$fpsLimitApplied = false;
        }
    }
}
