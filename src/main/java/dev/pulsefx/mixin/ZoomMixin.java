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

@Mixin(GameRenderer.class)
public abstract class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void pulsefx$zoom(Camera camera, float tickDelta, boolean changingFov,
                              CallbackInfoReturnable<Float> cir) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null || mc.currentScreen != null) return;
        boolean active = FeatureManager.find("Zoom").map(f -> f.enabled()).orElse(false);
        if (active && GLFW.glfwGetKey(mc.getWindow().getHandle(), GLFW.GLFW_KEY_C) == GLFW.GLFW_PRESS) {
            cir.setReturnValue(Math.max(5.0F, cir.getReturnValue() / 4.0F));
        }
    }
}
