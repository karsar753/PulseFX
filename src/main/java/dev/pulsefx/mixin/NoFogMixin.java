package dev.pulsefx.mixin;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import net.minecraft.client.render.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(FogRenderer.class)
public abstract class NoFogMixin {

    @ModifyArgs(
            method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"
            )
    )
    private void pulsefx$removeFog(Args args) {
        Feature feature = FeatureManager.find("No Fog").orElse(null);
        if (feature == null || !feature.enabled()) return;

        args.set(3, 0.0f);
        args.set(4, 1_000_000.0f);
        args.set(5, 0.0f);
        args.set(6, 1_000_000.0f);
        args.set(7, 1_000_000.0f);
        args.set(8, 1_000_000.0f);
    }
}
