package dev.pulsefx.render;

import dev.pulsefx.feature.FeatureManager;

public final class PulseColors {
    private PulseColors() {}

    public static int accent() {
        String mode = FeatureManager.find("Client Color").map(f -> f.mode().toLowerCase(java.util.Locale.ROOT)).orElse("red");
        return switch (mode) {
            case "blue" -> 0xFF4A83FF;
            case "yellow" -> 0xFFFFD83D;
            case "acid" -> 0xFF9BEA35;
            case "white" -> 0xFFE8E8EE;
            case "black" -> 0xFF686872;
            case "burgundy" -> 0xFF8F1824;
            case "orange" -> 0xFFFF8A28;
            case "ocean" -> 0xFF25C5C9;
            case "red_yellow" -> 0xFFE53945;
            case "black_orange" -> 0xFFFF7626;
            case "green_red_white" -> 0xFF36B96B;
            case "yellow_green" -> 0xFFFFD83D;
            default -> 0xFFE53945;
        };
    }

    public static int secondary() {
        String mode = FeatureManager.find("Client Color").map(f -> f.mode().toLowerCase(java.util.Locale.ROOT)).orElse("red");
        return switch (mode) {
            case "red_yellow" -> 0xFFFFD83D;
            case "black_orange" -> 0xFF17171B;
            case "green_red_white" -> 0xFFE53945;
            case "yellow_green" -> 0xFF4F9D45;
            default -> accent();
        };
    }

    public static int tertiary() {
        String mode = FeatureManager.find("Client Color").map(f -> f.mode().toLowerCase(java.util.Locale.ROOT)).orElse("red");
        return mode.equals("green_red_white") ? 0xFFF4F4F4 : accent();
    }
}
