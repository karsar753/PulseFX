
package dev.pulsefx.mixin;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void pulsefx$viewModelPush(
            AbstractClientPlayerEntity player,
            float tickProgress,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            CallbackInfo ci
    ) {
        matrices.push();

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player != player) {
            return;
        }

        boolean left = hand == Hand.OFF_HAND;

        Feature viewModel = FeatureManager.find("View Model").orElse(null);

        if (viewModel == null || !viewModel.enabled()) {
            return;
        }

        // Положение предмета
        matrices.translate(
                viewModel.viewModelX(left),
                viewModel.viewModelY(left),
                viewModel.viewModelZ(left)
        );

        // Поворот предмета в плоскости экрана
        float rotation = (float) viewModel.viewModelRotation(left);

        matrices.translate(0.5, 0.5, 0.5);
        matrices.multiply(
                RotationAxis.POSITIVE_Z.rotationDegrees(rotation)
        );
        matrices.translate(-0.5, -0.5, -0.5);

        // Масштаб предмета
        float scale = (float) viewModel.viewModelScale(left);

        matrices.scale(scale, scale, scale);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void pulsefx$viewModelPop(
            AbstractClientPlayerEntity player,
            float tickProgress,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            CallbackInfo ci
    ) {
        matrices.pop();
    }
}
