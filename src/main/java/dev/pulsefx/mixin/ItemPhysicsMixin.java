
package dev.pulsefx.mixin;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.math.RotationAxis;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// ФУНКЦИЯ ITEM PHYSICS: изменение положения и вращения выброшенных предметов.
@Mixin(ItemEntityRenderer.class)
public abstract class ItemPhysicsMixin {

    // ФУНКЦИЯ ITEM PHYSICS:
    // Хранит исходный возраст предмета до изменения анимации.
    @Unique
    private float pulsefx$originalAge;

    // ФУНКЦИЯ ITEM PHYSICS:
    // Хранит исходное смещение предмета.
    @Unique
    private float pulsefx$originalOffset;

    // ФУНКЦИЯ ITEM PHYSICS:
    // Показывает, были ли изменены параметры отрисовки.
    @Unique
    private boolean pulsefx$stateModified;

    // ФУНКЦИЯ ITEM PHYSICS:
    // Подготавливает матрицу и изменяет анимацию предмета перед отрисовкой.
    @Inject(method = "render", at = @At("HEAD"))
    private void pulsefx$itemPhysicsPush(
            ItemEntityRenderState state,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            CameraRenderState cameraState,
            CallbackInfo ci
    ) {
        // Сохраняет матрицу, чтобы после отрисовки восстановить её.
        matrices.push();

        // Получает настройки функции Item Physics.
        Feature feature = FeatureManager.find("Item Physics").orElse(null);

        pulsefx$stateModified = false;

        // Если функция выключена, оставляет стандартную физику Minecraft.
        if (feature == null || !feature.enabled()) {
            return;
        }

        // Сохраняет исходные параметры анимации предмета.
        pulsefx$originalAge = state.age;
        pulsefx$originalOffset = state.uniqueOffset;

        // ФУНКЦИЯ ITEM PHYSICS:
        // Компенсирует стандартное вращение Minecraft,
        // сохраняя исходную фазу покачивания предмета.
        state.age = pulsefx$originalAge * 2.0f
                + 20.0f * pulsefx$originalOffset;

        state.uniqueOffset = -pulsefx$originalAge / 10.0f
                - pulsefx$originalOffset;

        pulsefx$stateModified = true;

        // ФУНКЦИЯ ITEM PHYSICS:
        // Немного приподнимает предмет и наклоняет его на 90 градусов.
        matrices.translate(0.0, 0.08, 0.0);
        matrices.multiply(
                RotationAxis.POSITIVE_X.rotationDegrees(90.0f)
        );
    }

    // ФУНКЦИЯ ITEM PHYSICS:
    // Восстанавливает исходные параметры после отрисовки предмета.
    @Inject(method = "render", at = @At("RETURN"))
    private void pulsefx$itemPhysicsPop(
            ItemEntityRenderState state,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            CameraRenderState cameraState,
            CallbackInfo ci
    ) {
        // Возвращает исходный возраст и смещение предмета.
        if (pulsefx$stateModified) {
            state.age = pulsefx$originalAge;
            state.uniqueOffset = pulsefx$originalOffset;
            pulsefx$stateModified = false;
        }

        // Восстанавливает исходную матрицу отрисовки.
        matrices.pop();
    }
}
