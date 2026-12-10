
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.PulseColors;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntityRenderer.class)
public abstract class HitColorMixin<T extends LivingEntity, M extends EntityModel<T>> {

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;IIFFFF)V"
            )
    )
    private void pulsefx$applyHitColor(
            M model,
            MatrixStack matrices,
            VertexConsumer vertices,
            int light,
            int overlay,
            float red,
            float green,
            float blue,
            float alpha,
            T entity
    ) {
        boolean hitColorEnabled = FeatureManager.find("Hit Color")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (hitColorEnabled
                && entity instanceof PlayerEntity
                && entity.hurtTime > 0) {

            int color = PulseColors.accent();

            red = ((color >> 16) & 0xFF) / 255.0F;
            green = ((color >> 8) & 0xFF) / 255.0F;
            blue = (color & 0xFF) / 255.0F;
        }

        model.render(
                matrices,
                vertices,
                light,
                overlay,
                red,
                green,
                blue,
                alpha
        );
    }
}
