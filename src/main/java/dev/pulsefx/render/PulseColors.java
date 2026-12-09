
package dev.pulsefx.render;

import dev.pulsefx.feature.FeatureManager;

/** Shared nine-color palette used by the menu and HUD. */
public final class PulseColors {
    private PulseColors() {}

    public static int accent() {
        String mode = FeatureManager.find("Client Color")
                .map(f -> f.mode().toLowerCase(java.util.Locale.ROOT))
                .orElse("red");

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
            default -> 0xFFE53945;
        };
    }
}
