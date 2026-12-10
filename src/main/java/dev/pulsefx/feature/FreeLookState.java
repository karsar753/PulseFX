
package dev.pulsefx.feature;

import net.minecraft.entity.player.PlayerEntity;

public final class FreeLookState {
    private static boolean initialized;
    private static float cameraYaw;
    private static float cameraPitch;

    private FreeLookState() {}

    public static boolean enabled() {
        return FeatureManager.find("Free Look")
                .map(Feature::enabled)
                .orElse(false);
    }

    public static void initialize(PlayerEntity player) {
        if (!initialized) {
            cameraYaw = player.getYaw();
            cameraPitch = player.getPitch();
            initialized = true;
        }
    }

    public static void rotate(
            double deltaX,
            double deltaY,
            double sensitivity
    ) {
        cameraYaw += (float) (deltaX * sensitivity);
        cameraPitch += (float) (deltaY * sensitivity);

        cameraPitch = Math.max(
                -90.0F,
                Math.min(90.0F, cameraPitch)
        );
    }

    public static float yaw() {
        return cameraYaw;
    }

    public static float pitch() {
        return cameraPitch;
    }

    public static void reset() {
        initialized = false;
    }
}
