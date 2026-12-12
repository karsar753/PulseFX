
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// ФУНКЦИЯ FAST EXP: ускорение использования бутылочек опыта.
@Mixin(MinecraftClient.class)
public abstract class FastExpMixin {

    // ФУНКЦИЯ FAST EXP:
    // Доступ к задержке использования предметов Minecraft.
    @Shadow
    private int itemUseCooldown;

    // ФУНКЦИЯ FAST EXP:
    // Сбрасывает задержку каждый тик, пока активна функция
    // и игрок держит бутылочку опыта.
    @Inject(method = "tick", at = @At("HEAD"))
    private void pulsefx$refreshFastExpCooldown(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;

        if (isFastExpActive(client)) {
            itemUseCooldown = 0;
        }
    }

    // ФУНКЦИЯ FAST EXP:
    // Проверяет, включена ли функция, зажата ли клавиша использования
    // и находится ли бутылочка опыта в основной или второй руке.
    private boolean isFastExpActive(MinecraftClient client) {
        if (client.player == null || !client.options.useKey.isPressed()) {
            return false;
        }

        boolean enabled = FeatureManager.find("Fast EXP")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (!enabled) return false;

        return client.player.getMainHandStack().isOf(Items.EXPERIENCE_BOTTLE)
                || client.player.getOffHandStack().isOf(Items.EXPERIENCE_BOTTLE);
    }

    // ФУНКЦИЯ FAST EXP:
    // Дополнительно сбрасывает задержку непосредственно перед использованием предмета.
    @Inject(
            method = "doItemUse",
            at = @At("HEAD")
    )
    private void pulsefx$fastExp(CallbackInfo ci) {

        MinecraftClient client = (MinecraftClient) (Object) this;

        if (client.player == null) {
            return;
        }

        boolean enabled = FeatureManager.find("Fast EXP")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (!enabled) {
            return;
        }

        if (!client.options.useKey.isPressed()) {
            return;
        }

        boolean mainHand =
                client.player.getMainHandStack()
                        .isOf(Items.EXPERIENCE_BOTTLE);

        boolean offHand =
                client.player.getOffHandStack()
                        .isOf(Items.EXPERIENCE_BOTTLE);

        if (mainHand || offHand) {
            itemUseCooldown = 0;
        }
    }
}
