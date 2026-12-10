
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FreeLookState;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    protected abstract void setRotation(
            float yaw,
            float pitch
    );

    @Inject(
            method = "update(Lnet/minecraft/world/BlockView;Lnet/minecraft/entity/Entity;ZZF)V",
            at = @At("TAIL")
    )
    private void pulsefx$freeLookCamera(
            BlockView area,
            Entity focusedEntity,
            boolean thirdPerson,
            boolean inverseView,
            float tickDelta,
            CallbackInfo ci
    ) {
        MinecraftClient client =
                MinecraftClient.getInstance();

        if (FreeLookState.enabled()
                && client.player != null
                && client.currentScreen == null) {

            FreeLookState.initialize(client.player);

            setRotation(
                    FreeLookState.yaw(),
                    FreeLookState.pitch()
            );
        }
    }
}
