
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.PulseColors;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class HitColorMixin {

    @Inject(
            method = "getMixColor",
            at = @At("HEAD"),
            cancellable = true
    )
    private void pulsefx$applyHitColor(
            LivingEntityRenderState state,
            CallbackInfoReturnable<Integer> cir
    ) {
        boolean enabled = FeatureManager.find("Hit Color")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (!enabled) {
            return;
        }

        if (!(state instanceof PlayerEntityRenderState)) {
            return;
        }

        if (!state.hurt) {
            return;
        }

        cir.setReturnValue(PulseColors.accent());
    }
}
