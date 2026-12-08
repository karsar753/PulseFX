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

        add("HUD", "Отображение ника, пинга, FPS и активного таргета.", "HUD");
        add("No Fire", "Убирает огонь с экрана.", "RENDER");
        add("Auto Fish", "Автоматически перезабрасывает удочку после улова.", "RENDER");
        add("Tape Mouse", "Автоматическое нажатие левой кнопки мыши.", "RENDER");
        add("Client Display", "Показывает значок PulseFX в таб-листе.", "VISUALS");
        add("World Time", "Клиентское изменение времени суток.", "VISUALS");
        add("Client Color", "Цветовая тема интерфейса PulseFX.", "VISUALS");

        add("China Hat", "Косметическая шляпа из BUBBLE + WATER над игроками из списка Friends.", "VISUALS");
        add("Jump Circle", "Огненный круг FLAME + LAVA_FIRE при прыжке.", "VISUALS");
        add("Trails", "Оставляет визуальный след за движением игрока.", "RENDER");
        add("Friends", "Локальный список друзей. Команды: /pulsefx friend add|remove|list.", "RENDER");
        add("Configs", "Сохранение и загрузка конфигурации PulseFX.", "RENDER");

        find("Target ESP").ifPresent(f -> { f.setMode("souls"); f.setAmount(2.0); f.setSpeed(3.0); });
        find("World Particle").ifPresent(f -> { f.setMode("snow"); f.setAmount(75); f.setSpeed(3); });
        find("World Time").ifPresent(f -> f.setMode("day"));
        find("Client Color").ifPresent(f -> f.setMode("red"));
        find("China Hat").ifPresent(f -> { f.setSize(1.0); f.setSpeed(1.0); f.setAmount(24.0); f.setThickness(2.0); });
        find("Jump Circle").ifPresent(f -> { f.setSize(1.0); f.setSpeed(1.0); f.setAmount(3.0); });
        find("Tape Mouse").ifPresent(f -> f.setIntervalTicks(10));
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
