
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.PulseColors;

import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// ФУНКЦИЯ HIT COLOR: изменение цвета эффекта получения урона у игроков.
@Mixin(LivingEntityRenderer.class)
public abstract class HitColorMixin {

    // ФУНКЦИЯ HIT COLOR:
    // Подменяет цвет эффекта урона, если функция включена.
    @Inject(
            method = "getMixColor",
            at = @At("HEAD"),
            cancellable = true
    )
    private void pulsefx$applyHitColor(
            LivingEntityRenderState state,
            CallbackInfoReturnable<Integer> cir
    ) {
        // Проверяет, включена ли функция Hit Color.
        boolean enabled = FeatureManager.find("Hit Color")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (!enabled) {
            return;
        }

        // Изменяет цвет только у игроков, не у всех существ.
        if (!(state instanceof PlayerEntityRenderState)) {
            return;
        }

        // Проверяет, получает ли игрок урон в данный момент.
        if (!state.hurt) {
            return;
        }

        // Устанавливает акцентный цвет PulseFX вместо стандартного.
        cir.setReturnValue(PulseColors.accent());
    }
}
