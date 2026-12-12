
package dev.pulsefx.render;

import dev.pulsefx.feature.FeatureManager;

// ФУНКЦИЯ CLIENT COLOR:
// Общая палитра из 17 цветов для меню, HUD и других элементов PulseFX.
public final class PulseColors {

    // Запрещает создание экземпляров класса.
    private PulseColors() {}

    // ФУНКЦИЯ CLIENT COLOR:
    // Получает выбранный цвет из FeatureManager и возвращает его ARGB-код.
    public static int accent() {

        // Получает название выбранного цвета.
        // Если настройка отсутствует, используется красный.
        String mode = FeatureManager.find("Client Color")
                .map(f -> f.mode().toLowerCase(java.util.Locale.ROOT))
                .orElse("red");

        // ФУНКЦИЯ CLIENT COLOR:
        // Сопоставляет название цвета с его ARGB-значением.
        return switch (mode) {
            case "blue" -> 0xFF4A83FF;
            case "yellow" -> 0xFFFFD83D;
            case "acid" -> 0xFF9BEA35;
            case "white" -> 0xFFE8E8EE;
            case "black" -> 0xFF686872;
            case "burgundy" -> 0xFF8F1824;
            case "orange" -> 0xFFFF8A28;
            case "ocean" -> 0xFF25C5C9;
            case "cyan" -> 0xFF55DDF2;
            case "beige" -> 0xFFD8C3A5;
            case "dark_green" -> 0xFF176B3A;
            case "pink" -> 0xFFFF78B7;
            case "brown" -> 0xFF8B5A2B;
            case "lemon" -> 0xFFE6F542;
            case "purple" -> 0xFF9B59FF;
            case "crystal" -> 0xFFBDEFFF;
            case "neon" -> 0xFF39FF14;

            // Стандартный красный цвет.
            default -> 0xFFE53945;
        };
    }
}
