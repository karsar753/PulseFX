
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FreeLookState;
import net.minecraft.client.Mouse;
import net.minecraft.client.MinecraftClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class MouseMixin {

    @Shadow
    private double cursorDeltaX;

    @Shadow
    private double cursorDeltaY;

    @Shadow
    private MinecraftClient client;

    @Inject(
            method = "updateMouse",
            at = @At("HEAD"),
            cancellable = true
    )
    private void pulsefx$freeLookMouse(
            double timeDelta,
            CallbackInfo ci
    ) {
        if (!FreeLookState.enabled()
                || client.player == null
                || client.currentScreen != null) {
            FreeLookState.reset();
            return;
        }

        FreeLookState.initialize(client.player);

        double sensitivity =
                client.options.getMouseSensitivity().getValue();

        double scaled = sensitivity * 0.6 + 0.2;

        double mouseScale =
                scaled * scaled * scaled * 8.0 * 0.15;

        FreeLookState.rotate(
                cursorDeltaX,
                cursorDeltaY,
                mouseScale
        );

        cursorDeltaX = 0.0;
        cursorDeltaY = 0.0;

        ci.cancel();
    }
}
