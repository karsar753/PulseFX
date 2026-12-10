package dev.pulsefx.mixin;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.render.item.HeldItemRenderer;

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

        Feature feature = FeatureManager.find("View Model").orElse(null);

        if (feature == null || !feature.enabled()) {
            return;
        }

        boolean left = hand == Hand.OFF_HAND;
        matrices.translate(
                feature.viewModelX(left),
                feature.viewModelY(left),
                feature.viewModelZ(left)
        );

        float scale = (float) feature.viewModelScale(left);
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
