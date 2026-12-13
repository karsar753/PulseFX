
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class SmartOptimizerMixin {

    @Inject(
            method = "render",
            at = @At("HEAD"),
            cancellable = true
    )
    private <E extends BlockEntity> void pulsefx$optimizeBlockEntityRendering(
            E blockEntity,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            CallbackInfo ci
    ) {
        boolean enabled = FeatureManager.find("Smart Optimizer")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (!enabled) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || blockEntity == null) {
            return;
        }

        double x = blockEntity.getPos().getX() + 0.5;
        double y = blockEntity.getPos().getY() + 0.5;
        double z = blockEntity.getPos().getZ() + 0.5;

        if (client.player.squaredDistanceTo(x, y, z) > 48.0 * 48.0) {
            ci.cancel();
        }
    }
}
