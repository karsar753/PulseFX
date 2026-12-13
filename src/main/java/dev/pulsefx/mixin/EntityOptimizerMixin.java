
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderManager.class)
public abstract class EntityOptimizerMixin {

    @Inject(
            method = "shouldRender",
            at = @At("RETURN"),
            cancellable = true
    )
    private <E extends Entity> void pulsefx$optimizeEntityRendering(
            E entity,
            net.minecraft.client.render.Frustum frustum,
            double x,
            double y,
            double z,
            CallbackInfoReturnable<Boolean> cir
    ) {
        boolean enabled = FeatureManager.find("Entity Optimizer")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (!enabled || !cir.getReturnValue()) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || entity instanceof PlayerEntity) {
            return;
        }

        if (entity.squaredDistanceTo(client.player) > 64.0 * 64.0) {
            cir.setReturnValue(false);
        }
    }
}
