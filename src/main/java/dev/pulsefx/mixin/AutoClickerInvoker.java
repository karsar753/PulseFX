
package dev.pulsefx.mixin;

import net.minecraft.client.MinecraftClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

// ФУНКЦИЯ AUTO CLICKER: доступ к внутреннему методу атаки Minecraft.
@Mixin(MinecraftClient.class)
public interface AutoClickerInvoker {

    // ФУНКЦИЯ AUTO CLICKER:
    // Вызов doAttack() из MinecraftClient для выполнения атаки.
    @Invoker("doAttack")
    boolean pulsefx$invokeDoAttack();
}
