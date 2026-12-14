package dev.pulsefx.mixin;

public final class ItemGlowState {

    private static final ThreadLocal<String> ACTIVE_MODE =
            new ThreadLocal<>();

    private ItemGlowState() {
    }

    public static void setMode(String mode) {
        ACTIVE_MODE.set(mode);
    }

    public static boolean isActive(String mode) {
        return mode != null && mode.equals(ACTIVE_MODE.get());
    }

    public static void clear() {
        ACTIVE_MODE.remove();
    }
}
