
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// ФУНКЦИЯ NO FIRE: отключение изображения огня на экране игрока.
@Mixin(InGameOverlayRenderer.class)
public abstract class NoFireOverlayMixin {

    // ФУНКЦИЯ NO FIRE:
    // Отменяет отрисовку огненного оверлея, если функция включена.
    @Inject(
            method = "renderFireOverlay(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/texture/Sprite;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void pulsefx$hideFire(
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            Sprite sprite,
            CallbackInfo ci
    ) {
        // Проверяет, включена ли функция No Fire.
        if (FeatureManager.find("No Fire")
                .map(feature -> feature.enabled())
                .orElse(false)) {
            // Отменяет отрисовку огня на экране.
            ci.cancel();
        }
    }
}
