package dev.pulsefx.mixin;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class ItemGlowMixin {

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void pulsefx$beginGlow(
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
        ItemGlowState.clear();

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player != player || item.isEmpty()) {
            return;
        }

        Feature feature = FeatureManager.find("Item Glow").orElse(null);

        if (feature == null || !feature.enabled()) {
            return;
        }

        String mode = feature.mode().toLowerCase(
                java.util.Locale.ROOT
        );

        if (mode.equals("glint") || mode.equals("neon")) {
            ItemGlowState.setMode(mode);
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void pulsefx$endGlow(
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
        ItemGlowState.clear();
    }
}
