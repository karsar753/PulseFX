package dev.pulsefx.feature;

import java.util.*;

public final class FeatureManager {
    private static final List<Feature> FEATURES = new ArrayList<>();
    private FeatureManager() {}

    public static void registerDefaults() {
        if (!FEATURES.isEmpty()) return;

        add("Target ESP", "Подсвечивает цель частицами и показывает активную цель в HUD: Souls / Client.", "VISUALS");
        add("Attack Particle", "Локальные частицы при атаке: Stars / Snow.", "VISUALS");
        add("World Particle", "Декоративные частицы в игровом мире: Stars / Snow.", "VISUALS");
        add("Hit Sounds", "Звуковой эффект при атаке по сущности.", "VISUALS");

        add("HUD", "Отображение логотипа PFX, FPS, пинга, ника и активной цели.", "HUD");

        add("China Hat", "Косметическая шляпа из частиц над игроками из списка Friends.", "RENDER");
        add("Jump Circle", "Круговой визуальный эффект при прыжке.", "RENDER");
        add("Trails", "Оставляет визуальный след за движением игрока.", "RENDER");
        add("Friends", "Локальный список друзей. Команды: /pulsefx friend add|remove|list.", "RENDER");
        add("Configs", "Сохранение и загрузка конфигурации PulseFX.", "RENDER");

        find("Target ESP").ifPresent(f -> f.setMode("souls"));
        find("Hit Sounds").ifPresent(f -> f.setMode("classic"));
    }

    private static void add(String name, String description, String category) {
        FEATURES.add(new Feature(name, description, category));
    }
    public static List<Feature> all() { return Collections.unmodifiableList(FEATURES); }
    public static Optional<Feature> find(String name) {
        return FEATURES.stream().filter(f -> f.name().equals(name)).findFirst();
    }
}
