package dev.pulsefx.feature;

import java.util.*;

public final class FeatureManager {
    private static final List<Feature> FEATURES = new ArrayList<>();
    private FeatureManager() {}
    public static void registerDefaults() {
        if (!FEATURES.isEmpty()) return;
        add("Target ESP", "Подсвечивает цель частицами и показывает активную цель в HUD: Souls / Client.", "Combat");
        add("China Hat", "Косметическая шляпа из частиц над игроками из списка Friends.", "Render");
        add("Jump Circle", "Круговой визуальный эффект при прыжке.", "Render");
        add("Trails", "Оставляет визуальный след за движением игрока.", "Render");
        add("Attack Particle", "Локальные частицы при атаке: Stars / Snow.", "Particles");
        add("Hit Sounds", "Звуковой эффект при атаке по сущности. M — выбор звука, размер — громкость, скорость — высота тона.", "Combat");
        add("World Particle", "Декоративные частицы в игровом мире: Stars / Snow.", "Particles");
        add("Friends", "Локальный список друзей. Команды: /pulsefx friend add|remove|list.", "Utility");
        add("Configs", "Сохранение и загрузка конфигурации PulseFX.", "Utility");
        add("HUD", "Отображение логотипа PFX, FPS, пинга, ника и активной цели.", "HUD");
        find("Target ESP").ifPresent(f -> f.setMode("souls"));
        find("Hit Sounds").ifPresent(f -> f.setMode("classic"));
    }
    private static void add(String n, String d, String c) { FEATURES.add(new Feature(n, d, c)); }
    public static List<Feature> all() { return Collections.unmodifiableList(FEATURES); }
    public static Optional<Feature> find(String name) { return FEATURES.stream().filter(f -> f.name().equals(name)).findFirst(); }
}
