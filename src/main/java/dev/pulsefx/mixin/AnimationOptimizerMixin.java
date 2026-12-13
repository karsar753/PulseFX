
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class AnimationOptimizerMixin {

    @Inject(
            method = "updateRenderState",
            at = @At("TAIL")
    )
    private void pulsefx$optimizeItemAnimation(
            net.minecraft.entity.ItemEntity entity,
            ItemEntityRenderState state,
            float tickProgress,
            CallbackInfo ci
    ) {
        boolean enabled = FeatureManager.find("Animation Optimizer")
                .map(feature -> feature.enabled())
                .orElse(false);

        boolean itemPhysicsEnabled = FeatureManager.find("Item Physics")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (!enabled || itemPhysicsEnabled) {
            return;
        }

        // Отключает покачивание и вращение выброшенных предметов.
        state.age = 0.0F;
        state.uniqueOffset = 0.0F;
    }
}
