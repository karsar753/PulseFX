package dev.pulsefx.util;

/**
 * Общее состояние функции Item Glow.
 *
 * Класс находится вне пакета mixin,
 * чтобы его можно было безопасно использовать
 * из нескольких Mixin-классов.
 */
public final class ItemGlowState {

    private static final ThreadLocal<String> ACTIVE_MODE =
            new ThreadLocal<>();

    private ItemGlowState() {
    }

    /**
     * Устанавливает активный режим подсветки.
     */
    public static void setMode(String mode) {
        if (mode == null || mode.isEmpty()) {
            ACTIVE_MODE.remove();
            return;
        }

        ACTIVE_MODE.set(mode);
    }

    /**
     * Проверяет, активен ли указанный режим.
     */
    public static boolean isActive(String mode) {
        return mode != null && mode.equals(ACTIVE_MODE.get());
    }

    /**
     * Сбрасывает состояние подсветки.
     */
    public static void clear() {
        ACTIVE_MODE.remove();
    }
}
