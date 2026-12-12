
package dev.pulsefx.mixin;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// ФУНКЦИЯ VIEW MODEL: изменение положения, поворота и размера предмета в руке.
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

    // ФУНКЦИЯ VIEW MODEL:
    // Применяет настройки View Model перед отрисовкой предмета.
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void pulsefx$viewModelPush(
            AbstractClientPlayerEntity player,
            float tickProgress,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            CallbackInfo ci
    ) {
        // Сохраняет исходное состояние матрицы перед изменениями.
        matrices.push();

        MinecraftClient client = MinecraftClient.getInstance();

        // Применяет настройки только к предмету локального игрока.
        if (client.player != player) {
            return;
        }

        // Определяет, отображается основная или вторая рука.
        boolean left = hand == Hand.OFF_HAND;

        // Получает настройки функции View Model.
        Feature viewModel = FeatureManager.find("View Model").orElse(null);

        // Если функция отсутствует или выключена, настройки не применяются.
        if (viewModel == null || !viewModel.enabled()) {
            return;
        }

        // ФУНКЦИЯ VIEW MODEL — ПОЗИЦИЯ:
        // Изменяет координаты предмета по осям X, Y и Z.
        matrices.translate(
                viewModel.viewModelX(left),
                viewModel.viewModelY(left),
                viewModel.viewModelZ(left)
        );

        // ФУНКЦИЯ VIEW MODEL — ПОВОРОТ:
        // Получает угол поворота предмета.
        float rotation = (float) viewModel.viewModelRotation(left);

        // Поворачивает предмет относительно его центра.
        matrices.translate(0.5, 0.5, 0.5);
        matrices.multiply(
                RotationAxis.POSITIVE_Z.rotationDegrees(rotation)
        );
        matrices.translate(-0.5, -0.5, -0.5);

        // ФУНКЦИЯ VIEW MODEL — МАСШТАБ:
        // Изменяет размер предмета в руке.
        float scale = (float) viewModel.viewModelScale(left);

        matrices.scale(scale, scale, scale);
    }

    // ФУНКЦИЯ VIEW MODEL:
    // Восстанавливает матрицу после завершения отрисовки предмета.
    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void pulsefx$viewModelPop(
            AbstractClientPlayerEntity player,
            float tickProgress,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            CallbackInfo ci
    ) {
        matrices.pop();
    }
}
