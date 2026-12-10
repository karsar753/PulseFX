
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.PulseColors;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class HitColorMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void pulsefx$applyHitColor(
            LivingEntity entity,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci
    ) {
        if (!pulsefx$isEnabled()) {
            return;
        }

        if (!(entity instanceof PlayerEntity)) {
            return;
        }

        if (entity.hurtTime <= 0) {
            return;
        }

        int color = PulseColors.accent();

        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;

        RenderSystem.setShaderColor(
                red,
                green,
                blue,
                1.0F
        );
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void pulsefx$resetColor(
            LivingEntity entity,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci
    ) {
        if (pulsefx$isEnabled()
                && entity instanceof PlayerEntity
                && entity.hurtTime > 0) {
            RenderSystem.setShaderColor(
                    1.0F,
                    1.0F,
                    1.0F,
                    1.0F
            );
        }
    }

    private boolean pulsefx$isEnabled() {
        return FeatureManager.find("Hit Color")
                .map(feature -> feature.enabled())
                .orElse(false);
    }
}
