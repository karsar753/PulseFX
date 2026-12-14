package dev.pulsefx.mixin;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.util.ItemGlowState;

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

import java.util.Locale;

@Mixin(HeldItemRenderer.class)
public abstract class ItemGlowMixin {

    /**
     * Начинает обработку Item Glow перед отрисовкой предмета.
     */
    @Inject(
            method = "renderFirstPersonItem",
            at = @At("HEAD")
    )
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
        // Сбрасываем предыдущее состояние.
        ItemGlowState.clear();

        MinecraftClient client = MinecraftClient.getInstance();

        // Проверяем, что отрисовывается предмет самого игрока.
        if (client.player != player || item.isEmpty()) {
            return;
        }

        // Получаем функцию Item Glow.
        Feature feature = FeatureManager.find("Item Glow")
                .orElse(null);

        if (feature == null || !feature.enabled()) {
            return;
        }

        String mode = feature.mode().toLowerCase(Locale.ROOT);

        // Поддерживаемые режимы.
        if (mode.equals("glint") || mode.equals("neon")) {
            ItemGlowState.setMode(mode);
        }
    }

    /**
     * Завершает обработку Item Glow после отрисовки предмета.
     */
    @Inject(
            method = "renderFirstPersonItem",
            at = @At("RETURN")
    )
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
