
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Camera;

import org.lwjgl.glfw.GLFW;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// ФУНКЦИЯ ZOOM: приближение изображения при удержании клавиши C.
@Mixin(GameRenderer.class)
public abstract class ZoomMixin {

    // ФУНКЦИЯ ZOOM:
    // Изменяет поле зрения камеры после расчёта стандартного FOV Minecraft.
    @Inject(
            method = "getFov",
            at = @At("RETURN"),
            cancellable = true
    )
    private void pulsefx$zoom(
            Camera camera,
            float tickDelta,
            boolean changingFov,
            CallbackInfoReturnable<Float> cir
    ) {
        // Получает клиент Minecraft.
        MinecraftClient mc = MinecraftClient.getInstance();

        // Не применяет приближение, если окно недоступно
        // или открыто какое-либо меню.
        if (mc.getWindow() == null || mc.currentScreen != null) {
            return;
        }

        // Проверяет, включена ли функция Zoom.
        boolean active = FeatureManager.find("Zoom")
                .map(f -> f.enabled())
                .orElse(false);

        // ФУНКЦИЯ ZOOM:
        // При удержании C уменьшает FOV в четыре раза.
        if (active && GLFW.glfwGetKey(
                mc.getWindow().getHandle(),
                GLFW.GLFW_KEY_C
        ) == GLFW.GLFW_PRESS) {

            // Не позволяет FOV стать меньше 5 градусов.
            cir.setReturnValue(
                    Math.max(5.0F, cir.getReturnValue() / 4.0F)
            );
        }
    }
}
