
package dev.pulsefx.mixin;

import dev.pulsefx.render.DamageIndicator;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// ФУНКЦИЯ DAMAGE INDICATOR:
// Отслеживание цели при выполнении атаки игрока.
@Mixin(MinecraftClient.class)
public abstract class DamageIndicatorMixin {

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Сохраняет цель и её здоровье непосредственно перед атакой.
    @Inject(method = "doAttack", at = @At("HEAD"))
    private void pulsefx$beginDamageTracking(
            CallbackInfoReturnable<Boolean> cir
    ) {
        MinecraftClient client = (MinecraftClient) (Object) this;

        if (client.crosshairTarget instanceof EntityHitResult hitResult) {
            DamageIndicator.beginAttack(hitResult.getEntity());
        }
    }
}
