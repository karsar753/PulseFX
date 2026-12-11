package dev.pulsefx.mixin;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.item.HeldItemRenderer;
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
        if (client.player != player) return;

        boolean left = hand == Hand.OFF_HAND;

        Feature viewModel = FeatureManager.find("View Model").orElse(null);
        if (viewModel != null && viewModel.enabled()) {
            matrices.translate(
                    viewModel.viewModelX(left),
                    viewModel.viewModelY(left),
                    viewModel.viewModelZ(left)
            );

            float scale = (float) viewModel.viewModelScale(left);
            matrices.scale(scale, scale, scale);
        }

        Feature swing = FeatureManager.find("Swing Animation").orElse(null);
        if (swing != null && swing.enabled()) {
            applySwingAnimation(matrices, swing.mode(), swingProgress);
        }
    }

    private static void applySwingAnimation(
            MatrixStack matrices,
            String mode,
            float swingProgress
    ) {
        float progress = Math.max(0.0f, Math.min(1.0f, swingProgress));
        float wave = (float) Math.sin(progress * Math.PI);
        float eased = (float) (1.0 - Math.pow(1.0 - progress, 3.0));

        matrices.translate(0.5, 0.5, 0.5);

        switch (mode.toLowerCase(java.util.Locale.ROOT)) {
            case "punch" -> {
                matrices.translate(0.0, 0.0, -0.22f * wave);
                matrices.multiply(
                        RotationAxis.POSITIVE_X.rotationDegrees(-18.0f * wave)
                );
            }

            case "spin" -> matrices.multiply(
                    RotationAxis.POSITIVE_Y.rotationDegrees(360.0f * progress)
            );

            case "inverted" -> {
                matrices.multiply(
                        RotationAxis.POSITIVE_Z.rotationDegrees(180.0f * wave)
                );
                matrices.translate(0.0, -0.10f * wave, 0.0);
                matrices.multiply(
                        RotationAxis.POSITIVE_X.rotationDegrees(34.0f * wave)
                );
            }

            case "tilt_left" -> {
                matrices.multiply(
                        RotationAxis.POSITIVE_Z.rotationDegrees(86.0f * wave)
                );
                matrices.multiply(
                        RotationAxis.POSITIVE_X.rotationDegrees(-22.0f * wave)
                );
            }

            case "tilt_right" -> {
                matrices.multiply(
                        RotationAxis.POSITIVE_Z.rotationDegrees(-86.0f * wave)
                );
                matrices.multiply(
                        RotationAxis.POSITIVE_X.rotationDegrees(22.0f * wave)
                );
            }

            case "slam" -> {
                matrices.translate(0.0, -0.16f * eased, -0.08f * eased);
                matrices.multiply(
                        RotationAxis.POSITIVE_X.rotationDegrees(68.0f * eased)
                );
            }

            case "smooth" -> {
                matrices.multiply(
                        RotationAxis.POSITIVE_X.rotationDegrees(28.0f * eased)
                );
                matrices.multiply(
                        RotationAxis.POSITIVE_Y.rotationDegrees(-14.0f * eased)
                );
            }

            case "wave" -> {
                float sideWave = (float) Math.sin(progress * Math.PI * 2.0);
                matrices.multiply(
                        RotationAxis.POSITIVE_Z.rotationDegrees(28.0f * sideWave)
                );
                matrices.multiply(
                        RotationAxis.POSITIVE_X.rotationDegrees(20.0f * wave)
                );
            }

            case "classic" -> {
                matrices.multiply(
                        RotationAxis.POSITIVE_X.rotationDegrees(42.0f * wave)
                );
                matrices.multiply(
                        RotationAxis.POSITIVE_Y.rotationDegrees(-20.0f * wave)
                );
            }

            default -> { }
        }

        matrices.translate(-0.5, -0.5, -0.5);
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
