
package dev.pulsefx.optimization;

import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

public final class ExtremeFpsManager {

    private static boolean applied = false;

    private static Integer oldViewDistance;
    private static Integer oldSimulationDistance;
    private static Double oldEntityDistance;

    private static Boolean oldEntityShadows;
    private static Boolean oldAmbientOcclusion;

    private static CloudRenderMode oldCloudMode;
    private static GraphicsMode oldGraphicsMode;
    private static ParticlesMode oldParticlesMode;

    private ExtremeFpsManager() {
    }

    /**
     * Проверяет состояние Extreme FPS.
     */
    public static void update(MinecraftClient client) {
        if (client == null || client.options == null) {
            return;
        }

        boolean enabled = FeatureManager.find("Extreme FPS")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (enabled && !applied) {
            apply(client);
        } else if (!enabled && applied) {
            restore(client);
        }
    }

    /**
     * Сохраняет настройки и применяет профиль Extreme FPS.
     */
    private static void apply(MinecraftClient client) {
        var options = client.options;

        // Сохраняем исходные настройки.
        oldViewDistance =
                options.getViewDistance().getValue();

        oldSimulationDistance =
                options.getSimulationDistance().getValue();

        oldEntityDistance =
                options.getEntityDistanceScaling().getValue();

        oldEntityShadows =
                options.getEntityShadows().getValue();

        oldAmbientOcclusion =
                options.getAo().getValue();

        oldCloudMode =
                options.getCloudRenderMode().getValue();

        oldGraphicsMode =
                options.getGraphicsMode().getValue();

        oldParticlesMode =
                options.getParticles().getValue();

        // Уменьшаем дальность прорисовки.
        options.getViewDistance().setValue(6);

        // Уменьшаем дальность симуляции.
        options.getSimulationDistance().setValue(4);

        // Уменьшаем дальность отображения сущностей.
        options.getEntityDistanceScaling().setValue(0.5);

        // Отключаем тени сущностей.
        options.getEntityShadows().setValue(false);

        // Отключаем сглаженное освещение.
        options.getAo().setValue(false);

        // Отключаем облака.
        options.getCloudRenderMode().setValue(
                CloudRenderMode.OFF
        );

        // Включаем быструю графику.
        options.getGraphicsMode().setValue(
                GraphicsMode.FAST
        );

        // Уменьшаем количество частиц.
        options.getParticles().setValue(
                ParticlesMode.MINIMAL
        );

        applied = true;
    }

    /**
     * Восстанавливает настройки до включения Extreme FPS.
     */
    private static void restore(MinecraftClient client) {
        if (!applied || oldViewDistance == null) {
            return;
        }

        var options = client.options;

        options.getViewDistance().setValue(
                oldViewDistance
        );

        options.getSimulationDistance().setValue(
                oldSimulationDistance
        );

        options.getEntityDistanceScaling().setValue(
                oldEntityDistance
        );

        options.getEntityShadows().setValue(
                oldEntityShadows
        );

        options.getAo().setValue(
                oldAmbientOcclusion
        );

        options.getCloudRenderMode().setValue(
                oldCloudMode
        );

        options.getGraphicsMode().setValue(
                oldGraphicsMode
        );

        options.getParticles().setValue(
                oldParticlesMode
        );

        // Сбрасываем сохранённые значения.
        applied = false;

        oldViewDistance = null;
        oldSimulationDistance = null;
        oldEntityDistance = null;

        oldEntityShadows = null;
        oldAmbientOcclusion = null;

        oldCloudMode = null;
        oldGraphicsMode = null;
        oldParticlesMode = null;
    }
}
