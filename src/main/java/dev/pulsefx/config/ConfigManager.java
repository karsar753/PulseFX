package dev.pulsefx.config;

import com.google.gson.*;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.friends.FriendsManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.charset.StandardCharsets;

public final class ConfigManager {
    private static final File FILE = FabricLoader.getInstance().getConfigDir().resolve("pulsefx.json").toFile();
    public static String theme = "Красно-чёрная";
    private ConfigManager() {}

    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("theme", theme);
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
            item.addProperty("showFps", f.showFps());
            item.addProperty("showPing", f.showPing());
            item.addProperty("showName", f.showName());
            item.addProperty("showTarget", f.showTarget());
            features.add(f.name(), item);
        }
        root.add("features", features);
        JsonArray friends = new JsonArray();
        for (String friend : FriendsManager.all()) friends.add(friend);
        root.add("friends", friends);
        FILE.getParentFile().mkdirs();
        try (Writer w = new OutputStreamWriter(new FileOutputStream(FILE), StandardCharsets.UTF_8)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(root, w);
        } catch (IOException e) { System.err.println("[PulseFX] Config save failed: " + e.getMessage()); }
    }

    public static void load() {
        if (!FILE.exists()) return;
        try (Reader r = new InputStreamReader(new FileInputStream(FILE), StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
            if (root.has("theme")) theme = root.get("theme").getAsString();
            if (root.has("friends") && root.get("friends").isJsonArray()) {
                java.util.List<String> names = new java.util.ArrayList<>();
                for (JsonElement e : root.getAsJsonArray("friends")) if (e.isJsonPrimitive()) names.add(e.getAsString());
                FriendsManager.replaceWith(names);
            }
            if (!root.has("features")) return;
            JsonObject features = root.getAsJsonObject("features");
            for (Feature f : FeatureManager.all()) {
                if (!features.has(f.name())) continue;
                JsonObject item = features.getAsJsonObject(f.name());
                if (item.has("enabled")) f.setEnabled(item.get("enabled").getAsBoolean());
                if (item.has("keyCode")) f.setKeyCode(item.get("keyCode").getAsInt());
                if (item.has("size")) f.setSize(item.get("size").getAsDouble());
                if (item.has("speed")) f.setSpeed(item.get("speed").getAsDouble());
                if (item.has("amount")) f.setAmount(item.get("amount").getAsDouble());
                if (item.has("thickness")) f.setThickness(item.get("thickness").getAsDouble());
                if (item.has("mode")) f.setMode(item.get("mode").getAsString());
                if (item.has("showFps")) f.setShowFps(item.get("showFps").getAsBoolean());
                if (item.has("showPing")) f.setShowPing(item.get("showPing").getAsBoolean());
                if (item.has("showName")) f.setShowName(item.get("showName").getAsBoolean());
                if (item.has("showTarget")) f.setShowTarget(item.get("showTarget").getAsBoolean());
            }
        } catch (Exception e) { System.err.println("[PulseFX] Config load failed: " + e.getMessage()); }
    }
}
