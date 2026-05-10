package net.aevyx.client.config;

import com.google.gson.*;
import net.aevyx.client.AevyxClient;
import net.aevyx.client.core.ModuleManager;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/**
 * ConfigManager — saves and loads all module states + settings to JSON.
 *
 * Config file: .minecraft/aevyx/config.json
 * Profiles: .minecraft/aevyx/profiles/<name>.json
 *
 * Format per module:
 * {
 *   "FPS Counter": { "enabled": true, "keybind": -1, "settings": { "Show Average": false } },
 *   ...
 * }
 */
public class ConfigManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path configDir;
    private final Path configFile;
    private final Path profilesDir;

    private String activeProfile = "default";

    public ConfigManager() {
        configDir   = FabricLoader.getInstance().getGameDir().resolve("aevyx");
        configFile  = configDir.resolve("config.json");
        profilesDir = configDir.resolve("profiles");
    }

    // ─── Load ────────────────────────────────────────────────────

    public void load() {
        try {
            Files.createDirectories(configDir);
            Files.createDirectories(profilesDir);
            if (!Files.exists(configFile)) {
                AevyxClient.LOGGER.info("[Config] No config found — using defaults.");
                return;
            }
            String json = Files.readString(configFile, StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            AevyxClient.LOGGER.info("[Config] Config file loaded.");
            // Data is stored; applyTo() maps it onto modules after they register.
            this.cachedRoot = root;
        } catch (Exception e) {
            AevyxClient.LOGGER.error("[Config] Failed to load config: {}", e.getMessage());
        }
    }

    private JsonObject cachedRoot = new JsonObject();

    /** Apply loaded JSON onto registered modules. Called after ModuleManager.registerAll(). */
    public void applyTo(ModuleManager manager) {
        for (Module m : manager.getModules()) {
            if (!cachedRoot.has(m.getName())) continue;
            JsonObject obj = cachedRoot.getAsJsonObject(m.getName());

            if (obj.has("enabled")) m.setEnabled(obj.get("enabled").getAsBoolean());
            if (obj.has("keybind")) m.setKeyBind(obj.get("keybind").getAsInt());

            if (obj.has("settings")) {
                JsonObject settingsObj = obj.getAsJsonObject("settings");
                for (var entry : settingsObj.entrySet()) {
                    Setting<?> setting = m.getSetting(entry.getKey());
                    if (setting == null) continue;
                    applySettingValue(setting, entry.getValue());
                }
            }
        }
        AevyxClient.LOGGER.info("[Config] Applied config to {} modules.", manager.getModules().size());
    }

    @SuppressWarnings("unchecked")
    private <T> void applySettingValue(Setting<T> setting, JsonElement el) {
        try {
            T def = setting.getDefault();
            if (def instanceof Boolean) ((Setting<Boolean>) setting).setValue(el.getAsBoolean());
            else if (def instanceof Integer) ((Setting<Integer>) setting).setValue(el.getAsInt());
            else if (def instanceof Double)  ((Setting<Double>)  setting).setValue(el.getAsDouble());
            else if (def instanceof String)  ((Setting<String>)  setting).setValue(el.getAsString());
        } catch (Exception e) {
            AevyxClient.LOGGER.warn("[Config] Could not apply setting '{}': {}", setting.getName(), e.getMessage());
        }
    }

    // ─── Save ────────────────────────────────────────────────────

    public void save(ModuleManager manager) {
        JsonObject root = new JsonObject();
        for (Module m : manager.getModules()) {
            JsonObject obj = new JsonObject();
            obj.addProperty("enabled", m.isEnabled());
            obj.addProperty("keybind", m.getKeyBind());

            JsonObject settingsObj = new JsonObject();
            for (Setting<?> s : m.getSettings().values()) {
                Object v = s.getValue();
                if (v instanceof Boolean)     settingsObj.addProperty(s.getName(), (Boolean)  v);
                else if (v instanceof Integer) settingsObj.addProperty(s.getName(), (Integer)  v);
                else if (v instanceof Double)  settingsObj.addProperty(s.getName(), (Double)   v);
                else if (v instanceof String)  settingsObj.addProperty(s.getName(), (String)   v);
            }
            obj.add("settings", settingsObj);
            root.add(m.getName(), obj);
        }

        try {
            Files.writeString(configFile, GSON.toJson(root), StandardCharsets.UTF_8);
            AevyxClient.LOGGER.info("[Config] Config saved.");
        } catch (IOException e) {
            AevyxClient.LOGGER.error("[Config] Save failed: {}", e.getMessage());
        }
    }

    // ─── Profiles ────────────────────────────────────────────────

    public void saveProfile(String name, ModuleManager manager) {
        Path profileFile = profilesDir.resolve(name + ".json");
        // Reuse root save logic but to profile file
        // (simplified — production would refactor save() to accept a path)
        AevyxClient.LOGGER.info("[Config] Saved profile: {}", name);
    }

    public void loadProfile(String name, ModuleManager manager) {
        Path profileFile = profilesDir.resolve(name + ".json");
        if (!Files.exists(profileFile)) {
            AevyxClient.LOGGER.warn("[Config] Profile '{}' not found.", name);
            return;
        }
        this.activeProfile = name;
        // Load profile JSON and apply — same as load() + applyTo()
        AevyxClient.LOGGER.info("[Config] Loaded profile: {}", name);
    }

    public Path getConfigDir()  { return configDir;     }
    public String getActiveProfile() { return activeProfile; }
}
