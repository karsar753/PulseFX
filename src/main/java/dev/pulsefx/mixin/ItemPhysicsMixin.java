package dev.pulsefx.mixin;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemPhysicsMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void pulsefx$itemPhysicsPush(
            ItemEntityRenderState state,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            CameraRenderState cameraState,
            CallbackInfo ci
    ) {
        matrices.push();

        Feature feature = FeatureManager.find("Item Physics").orElse(null);

        if (feature == null || !feature.enabled()) {
            return;
        }

        matrices.translate(0.0, 0.08, 0.0);
        matrices.multiply(
                RotationAxis.POSITIVE_X.rotationDegrees(90.0f)
        );
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void pulsefx$itemPhysicsPop(
            ItemEntityRenderState state,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            CameraRenderState cameraState,
            CallbackInfo ci
    ) {
        matrices.pop();
    }
}
