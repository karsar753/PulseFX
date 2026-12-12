
package dev.pulsefx.config;

import com.google.gson.*;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.friends.FriendsManager;
import dev.pulsefx.hud.PulseHud;
import dev.pulsefx.render.RenderWindows;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// ФУНКЦИЯ CONFIG MANAGER: управление конфигурацией PulseFX.
public final class ConfigManager {

    // ФУНКЦИЯ CONFIG: путь к файлу настроек PulseFX.
    // Конфигурация сохраняется в config/pulsefx.json.
    private static final File FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("pulsefx.json")
            .toFile();

    // ФУНКЦИЯ CONFIG: текущая цветовая тема клиента.
    public static String theme = "Красно-чёрная";

    // ФУНКЦИЯ CONFIG: запрет создания экземпляров ConfigManager.
    private ConfigManager() {}

    // ФУНКЦИЯ CONFIG: сохранение всех настроек PulseFX в JSON.
    public static void save() {
        JsonObject root = new JsonObject();

        // НАСТРОЙКА: сохранение выбранной темы.
        root.addProperty("theme", theme);

        // ФУНКЦИЯ HUD: сохранение позиции HUD.
        root.addProperty("hudX", PulseHud.x());
        root.addProperty("hudY", PulseHud.y());

        // ФУНКЦИЯ HUD WINDOWS: сохранение позиции и размера окон.
        // ФУНКЦИЯ DAMAGE INDICATOR: сохранение настроек окна урона.
        for (String id : new String[]{
                "targetInfo",
                "itemCooldown",
                "potionsList",
                "armorDisplay",
                "damageIndicator"
        }) {
            addPanelPosition(root, id);
            addPanelSize(root, id);
        }

        // ФУНКЦИЯ CLIENT FEATURES: сохранение настроек каждой функции.
        JsonObject features = new JsonObject();

        for (Feature feature : FeatureManager.all()) {
            JsonObject item = new JsonObject();

            // ОБЩИЕ НАСТРОЙКИ: состояние и клавиша активации.
            item.addProperty("enabled", feature.enabled());
            item.addProperty("keyCode", feature.keyCode());

            // НАСТРОЙКИ ВИЗУАЛА: размер, скорость, количество и толщина.
            item.addProperty("size", feature.size());
            item.addProperty("speed", feature.speed());
            item.addProperty("amount", feature.amount());
            item.addProperty("thickness", feature.thickness());

            // НАСТРОЙКА ОКОН: масштаб интерфейсных окон.
            item.addProperty("windowScale", feature.windowScale());

            // ФУНКЦИЯ VIEW MODEL: сохранение настроек обеих рук.
            for (boolean left : new boolean[]{true, false}) {
                String side = left ? "Left" : "Right";

                item.addProperty("viewModel" + side + "Scale",
                        feature.viewModelScale(left));
                item.addProperty("viewModel" + side + "X",
                        feature.viewModelX(left));
                item.addProperty("viewModel" + side + "Y",
                        feature.viewModelY(left));
                item.addProperty("viewModel" + side + "Z",
                        feature.viewModelZ(left));
                item.addProperty("viewModel" + side + "Rotation",
                        feature.viewModelRotation(left));
            }

            // ОБЩИЕ НАСТРОЙКИ ФУНКЦИЙ: режим и интервал.
            item.addProperty("mode", feature.mode());
            item.addProperty("intervalTicks", feature.intervalTicks());

            // ФУНКЦИЯ HUD: сохранение переключателей отображения информации.
            item.addProperty("showFps", feature.showFps());
            item.addProperty("showPing", feature.showPing());
            item.addProperty("showName", feature.showName());
            item.addProperty("showMsk", feature.showMsk());
            item.addProperty("showXyz", feature.showXyz());

            // Добавление настроек функции в общий JSON.
            features.add(feature.name(), item);
        }

        root.add("features", features);

        // ФУНКЦИЯ FRIENDS: сохранение списка друзей.
        JsonArray friends = new JsonArray();

        for (String friend : FriendsManager.all()) {
            friends.add(friend);
        }

        root.add("friends", friends);

        // СОХРАНЕНИЕ: создание папки конфигурации при необходимости.
        FILE.getParentFile().mkdirs();

        // СОХРАНЕНИЕ: запись JSON в файл в кодировке UTF-8.
        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(FILE),
                StandardCharsets.UTF_8
        )) {
            new GsonBuilder()
                    .setPrettyPrinting()
                    .create()
                    .toJson(root, writer);

        } catch (IOException e) {
            System.err.println(
                    "[PulseFX] Config save failed: " + e.getMessage()
            );
        }
    }

    // ФУНКЦИЯ HUD WINDOWS: сохранение координат окна.
    private static void addPanelPosition(JsonObject root, String id) {
        int[] position = RenderWindows.position(id);

        root.addProperty(id + "X", position[0]);
        root.addProperty(id + "Y", position[1]);
    }

    // ФУНКЦИЯ HUD WINDOWS: сохранение ширины и высоты окна.
    private static void addPanelSize(JsonObject root, String id) {
        int[] size = RenderWindows.size(id);

        root.addProperty(id + "W", size[0]);
        root.addProperty(id + "H", size[1]);
    }

    // ФУНКЦИЯ HUD WINDOWS: загрузка размера окна.
    private static void loadPanelSize(JsonObject root, String id) {
        if (root.has(id + "W") && root.has(id + "H")) {
            RenderWindows.setSize(
                    id,
                    root.get(id + "W").getAsInt(),
                    root.get(id + "H").getAsInt()
            );
        }
    }

    // ФУНКЦИЯ HUD WINDOWS: загрузка координат окна.
    private static void loadPanelPosition(JsonObject root, String id) {
        if (root.has(id + "X") && root.has(id + "Y")) {
            RenderWindows.setPosition(
                    id,
                    root.get(id + "X").getAsInt(),
                    root.get(id + "Y").getAsInt()
            );
        }
    }

    // ФУНКЦИЯ CONFIG: загрузка настроек PulseFX из JSON.
    public static void load() {
        // Если файла конфигурации ещё нет, загрузка не требуется.
        if (!FILE.exists()) {
            return;
        }

        // ЗАГРУЗКА: чтение JSON в кодировке UTF-8.
        try (Reader reader = new InputStreamReader(
                new FileInputStream(FILE),
                StandardCharsets.UTF_8
        )) {
            JsonObject root = JsonParser
                    .parseReader(reader)
                    .getAsJsonObject();

            // НАСТРОЙКА: загрузка цветовой темы.
            if (root.has("theme")) {
                theme = root.get("theme").getAsString();
            }

            // ФУНКЦИЯ HUD: восстановление позиции HUD.
            if (root.has("hudX") && root.has("hudY")) {
                PulseHud.setPosition(
                        root.get("hudX").getAsInt(),
                        root.get("hudY").getAsInt()
                );
            }

            // ФУНКЦИЯ HUD WINDOWS: восстановление позиций и размеров окон.
            // ФУНКЦИЯ DAMAGE INDICATOR: восстановление положения окна урона.
            for (String id : new String[]{
                    "targetInfo",
                    "itemCooldown",
                    "potionsList",
                    "armorDisplay",
                    "damageIndicator"
            }) {
                loadPanelPosition(root, id);
                loadPanelSize(root, id);
            }

            // ФУНКЦИЯ FRIENDS: загрузка списка друзей.
            loadFriends(root);

            // ФУНКЦИЯ CLIENT FEATURES: загрузка настроек функций.
            loadFeatures(root);

        } catch (Exception e) {
            System.err.println(
                    "[PulseFX] Config load failed: " + e.getMessage()
            );
        }
    }

    // ФУНКЦИЯ FRIENDS: восстановление списка друзей из JSON.
    private static void loadFriends(JsonObject root) {
        if (!root.has("friends")
                || !root.get("friends").isJsonArray()) {
            return;
        }

        List<String> names = new ArrayList<>();

        for (JsonElement element : root.getAsJsonArray("friends")) {
            if (element.isJsonPrimitive()) {
                names.add(element.getAsString());
            }
        }

        FriendsManager.replaceWith(names);
    }

    // ФУНКЦИЯ CLIENT FEATURES: восстановление настроек всех функций.
    private static void loadFeatures(JsonObject root) {
        if (!root.has("features")
                || !root.get("features").isJsonObject()) {
            return;
        }

        JsonObject features = root.getAsJsonObject("features");

        for (Feature feature : FeatureManager.all()) {
            if (!features.has(feature.name())
                    || !features.get(feature.name()).isJsonObject()) {
                continue;
            }

            JsonObject item = features.getAsJsonObject(feature.name());

            // ОБЩИЕ НАСТРОЙКИ: состояние функции и клавиша активации.
            if (item.has("enabled")) {
                feature.setEnabled(item.get("enabled").getAsBoolean());
            }

            if (item.has("keyCode")) {
                feature.setKeyCode(item.get("keyCode").getAsInt());
            }

            // НАСТРОЙКИ ВИЗУАЛА: восстановление размера, скорости,
            // количества и толщины.
            if (item.has("size")) {
                feature.setSize(item.get("size").getAsDouble());
            }

            if (item.has("speed")) {
                feature.setSpeed(item.get("speed").getAsDouble());
            }

            if (item.has("amount")) {
                feature.setAmount(item.get("amount").getAsDouble());
            }

            if (item.has("thickness")) {
                feature.setThickness(item.get("thickness").getAsDouble());
            }

            // НАСТРОЙКА ОКОН: восстановление масштаба.
            if (item.has("windowScale")) {
                feature.setWindowScale(
                        item.get("windowScale").getAsDouble()
                );
            }

            // ФУНКЦИЯ VIEW MODEL: восстановление параметров обеих рук.
            for (boolean left : new boolean[]{true, false}) {
                String side = left ? "Left" : "Right";
                String prefix = "viewModel" + side;

                if (item.has(prefix + "Scale")) {
                    feature.setViewModelScale(left,
                            item.get(prefix + "Scale").getAsDouble());
                }

                if (item.has(prefix + "X")) {
                    feature.setViewModelX(left,
                            item.get(prefix + "X").getAsDouble());
                }

                if (item.has(prefix + "Y")) {
                    feature.setViewModelY(left,
                            item.get(prefix + "Y").getAsDouble());
                }

                if (item.has(prefix + "Z")) {
                    feature.setViewModelZ(left,
                            item.get(prefix + "Z").getAsDouble());
                }

                if (item.has(prefix + "Rotation")) {
                    feature.setViewModelRotation(left,
                            item.get(prefix + "Rotation").getAsDouble());
                }
            }

            // ФУНКЦИЯ VIEW MODEL: перенос настроек из старого формата.
            if (item.has("viewModelScale")) {
                feature.setViewModelScale(false,
                        item.get("viewModelScale").getAsDouble());
            }

            if (item.has("viewModelX")) {
                feature.setViewModelX(false,
                        item.get("viewModelX").getAsDouble());
            }

            if (item.has("viewModelY")) {
                feature.setViewModelY(false,
                        item.get("viewModelY").getAsDouble());
            }

            if (item.has("viewModelZ")) {
                feature.setViewModelZ(false,
                        item.get("viewModelZ").getAsDouble());
            }

            // ОБЩИЕ НАСТРОЙКИ ФУНКЦИЙ: восстановление режима.
            if (item.has("mode")) {
                feature.setMode(item.get("mode").getAsString());
            }

            // ОБЩИЕ НАСТРОЙКИ ФУНКЦИЙ: восстановление интервала.
            if (item.has("intervalTicks")) {
                feature.setIntervalTicks(
                        item.get("intervalTicks").getAsInt()
                );
            }

            // ФУНКЦИЯ HUD: восстановление переключателей отображения.
            if (item.has("showFps")) {
                feature.setShowFps(item.get("showFps").getAsBoolean());
            }

            if (item.has("showPing")) {
                feature.setShowPing(item.get("showPing").getAsBoolean());
            }

            if (item.has("showName")) {
                feature.setShowName(item.get("showName").getAsBoolean());
            }

            if (item.has("showMsk")) {
                feature.setShowMsk(item.get("showMsk").getAsBoolean());
            }

            if (item.has("showXyz")) {
                feature.setShowXyz(item.get("showXyz").getAsBoolean());
            }
        }
    }
}
