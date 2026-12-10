
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightmapTextureManager.class)
public abstract class FulbrightMixin {

    @Inject(
            method = "getBrightness(Lnet/minecraft/world/dimension/DimensionType;I)F",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void pulsefx$fullbrightForDimension(
            DimensionType dimensionType,
            int lightLevel,
            CallbackInfoReturnable<Float> cir
    ) {
        if (isFulbrightEnabled()) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(
            method = "getBrightness(FI)F",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void pulsefx$fullbrightForAmbientLight(
            float ambientLight,
            int lightLevel,
            CallbackInfoReturnable<Float> cir
    ) {
        if (isFulbrightEnabled()) {
            cir.setReturnValue(1.0F);
        }
    }

    private static boolean isFulbrightEnabled() {
        return FeatureManager.find("Fulbright")
                .map(feature -> feature.enabled())
                .orElse(false);
    }
}
