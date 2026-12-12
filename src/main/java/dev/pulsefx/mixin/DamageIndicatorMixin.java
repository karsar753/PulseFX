package dev.pulsefx.mixin;

import dev.pulsefx.render.DamageIndicator;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// ФУНКЦИЯ DAMAGE INDICATOR:
// Получение цели в момент начала атаки игрока.
@Mixin(MinecraftClient.class)
public abstract class DamageIndicatorMixin {

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Перед атакой сохраняет цель и её текущее здоровье.
    @Inject(method = "doAttack", at = @At("HEAD"))
    private void pulsefx$beginDamageTracking(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;

        if (client.crosshairTarget instanceof EntityHitResult hitResult) {
            Entity target = hitResult.getEntity();
            DamageIndicator.beginAttack(target);
        }
    }
}
