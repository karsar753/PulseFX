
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

public final class ConfigManager {
    private static final File FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("pulsefx.json")
            .toFile();

    public static String theme = "Красно-чёрная";

    private ConfigManager() {}

    public static void save() {
        JsonObject root = new JsonObject();

        root.addProperty("theme", theme);
        root.addProperty("hudX", PulseHud.x());
        root.addProperty("hudY", PulseHud.y());
        addPanelPosition(root, "targetInfo");
        addPanelPosition(root, "itemCooldown");
        addPanelPosition(root, "potionsList");

        JsonObject features = new JsonObject();

        for (Feature f : FeatureManager.all()) {
            JsonObject item = new JsonObject();

            item.addProperty("enabled", f.enabled());
            item.addProperty("keyCode", f.keyCode());
            item.addProperty("size", f.size());
            item.addProperty("speed", f.speed());
            item.addProperty("amount", f.amount());
            item.addProperty("thickness", f.thickness());
            item.addProperty("mode", f.mode());
            item.addProperty("intervalTicks", f.intervalTicks());
            item.addProperty("showFps", f.showFps());
            item.addProperty("showPing", f.showPing());
            item.addProperty("showName", f.showName());

            features.add(f.name(), item);
        }

        root.add("features", features);

        JsonArray friends = new JsonArray();
        for (String friend : FriendsManager.all()) {
            friends.add(friend);
        }
        root.add("friends", friends);

        FILE.getParentFile().mkdirs();

        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(FILE),
                StandardCharsets.UTF_8
        )) {
            new GsonBuilder()
                    .setPrettyPrinting()
                    .create()
                    .toJson(root, writer);

        } catch (IOException e) {
            System.err.println("[PulseFX] Config save failed: " + e.getMessage());
        }
    }

    private static void addPanelPosition(JsonObject root, String id) {
        int[] pos = RenderWindows.position(id);
        root.addProperty(id + "X", pos[0]);
        root.addProperty(id + "Y", pos[1]);
    }

    private static void loadPanelPosition(JsonObject root, String id) {
        if (root.has(id + "X") && root.has(id + "Y")) {
            RenderWindows.setPosition(
                    id,
                    root.get(id + "X").getAsInt(),
                    root.get(id + "Y").getAsInt()
            );
        }
    }

    public static void load() {
        if (!FILE.exists()) return;

        try (Reader reader = new InputStreamReader(
                new FileInputStream(FILE),
                StandardCharsets.UTF_8
        )) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

            if (root.has("theme")) {
                theme = root.get("theme").getAsString();
            }

            if (root.has("hudX") && root.has("hudY")) {
                PulseHud.setPosition(
                        root.get("hudX").getAsInt(),
                        root.get("hudY").getAsInt()
                );
            }

            loadPanelPosition(root, "targetInfo");
            loadPanelPosition(root, "itemCooldown");
            loadPanelPosition(root, "potionsList");

            if (root.has("friends") && root.get("friends").isJsonArray()) {
                java.util.List<String> names = new java.util.ArrayList<>();

                for (JsonElement element : root.getAsJsonArray("friends")) {
                    if (element.isJsonPrimitive()) {
                        names.add(element.getAsString());
                    }
                }

                FriendsManager.replaceWith(names);
            }

            if (!root.has("features")) return;

            JsonObject features = root.getAsJsonObject("features");

            for (Feature f : FeatureManager.all()) {
                if (!features.has(f.name())) continue;

                JsonObject item = features.getAsJsonObject(f.name());

                if (item.has("enabled"))
                    f.setEnabled(item.get("enabled").getAsBoolean());

                if (item.has("keyCode"))
                    f.setKeyCode(item.get("keyCode").getAsInt());

                if (item.has("size"))
                    f.setSize(item.get("size").getAsDouble());

                if (item.has("speed"))
                    f.setSpeed(item.get("speed").getAsDouble());

                if (item.has("amount"))
                    f.setAmount(item.get("amount").getAsDouble());

                if (item.has("thickness"))
                    f.setThickness(item.get("thickness").getAsDouble());

                if (item.has("mode"))
                    f.setMode(item.get("mode").getAsString());

                if (item.has("intervalTicks"))
                    f.setIntervalTicks(item.get("intervalTicks").getAsInt());

                if (item.has("showFps"))
                    f.setShowFps(item.get("showFps").getAsBoolean());

                if (item.has("showPing"))
                    f.setShowPing(item.get("showPing").getAsBoolean());

                if (item.has("showName"))
                    f.setShowName(item.get("showName").getAsBoolean());
            }

            FeatureManager.find("Target ESP").ifPresent(f -> {
                f.setAmount(Math.max(1, Math.min(5, f.amount())));
                f.setSpeed(Math.max(1, Math.min(10, f.speed())));
            });

            FeatureManager.find("Jump Circle").ifPresent(f -> {
                f.setSize(Math.max(1, Math.min(3, f.size())));
                f.setAmount(Math.max(2, Math.min(5, f.amount())));
            });

            FeatureManager.find("World Particle").ifPresent(f -> {
                f.setAmount(Math.max(25, Math.min(250, f.amount())));
                f.setSpeed(Math.max(1, Math.min(10, f.speed())));
            });

        } catch (Exception e) {
            System.err.println("[PulseFX] Config load failed: " + e.getMessage());
        }
    }
}
