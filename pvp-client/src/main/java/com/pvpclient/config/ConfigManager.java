package com.pvpclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.pvpclient.PvPClient;
import com.pvpclient.hud.HudManager;
import com.pvpclient.module.Module;
import com.pvpclient.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * JSON configuration persistence: module states, settings, keybinds, HUD layout,
 * theme and active profile. Saves automatically (debounced) and supports
 * multiple profiles plus import/export.
 */
public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path configDir;
    private final Path profilesDir;
    private String activeProfile = "default";
    private boolean dirty;
    private long lastSaveMs;
    private Theme theme = Theme.preset("Pink");

    public ConfigManager() {
        this.configDir = FabricLoader.getInstance().getConfigDir().resolve("pvpclient");
        this.profilesDir = configDir.resolve("profiles");
    }

    public void init() {
        try {
            Files.createDirectories(profilesDir);
        } catch (IOException e) {
            PvPClient.LOGGER.warn("Failed to create config directory", e);
        }
        loadProfile(activeProfile);
    }

    public String getActiveProfile() {
        return activeProfile;
    }

    public Theme getTheme() {
        return theme;
    }

    public void setTheme(Theme theme) {
        this.theme = theme;
        markDirty();
    }

    public void markDirty() {
        dirty = true;
    }

    /** Called every tick; persists changes shortly after they happen. */
    public void tick() {
        if (!dirty) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastSaveMs > 800) {
            saveProfile(activeProfile);
            lastSaveMs = now;
            dirty = false;
        }
    }

    public void saveNow() {
        saveProfile(activeProfile);
        dirty = false;
        lastSaveMs = System.currentTimeMillis();
    }

    public List<String> listProfiles() {
        List<String> profiles = new ArrayList<>();
        try (var stream = Files.list(profilesDir)) {
            stream.filter(p -> p.getFileName().toString().endsWith(".json"))
                    .map(p -> p.getFileName().toString().replace(".json", ""))
                    .sorted()
                    .forEach(profiles::add);
        } catch (IOException e) {
            PvPClient.LOGGER.warn("Failed to list profiles", e);
        }
        if (!profiles.contains("default")) {
            profiles.add(0, "default");
        }
        return profiles;
    }

    public void switchProfile(String profile) {
        saveProfile(activeProfile);
        activeProfile = profile;
        loadProfile(profile);
        markDirty();
    }

    public void deleteProfile(String profile) {
        if (profile.equals("default")) {
            return;
        }
        try {
            Files.deleteIfExists(profilePath(profile));
        } catch (IOException e) {
            PvPClient.LOGGER.warn("Failed to delete profile {}", profile, e);
        }
    }

    public String exportProfile(String profile) {
        Path path = profilePath(profile);
        try {
            if (Files.exists(path)) return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            PvPClient.LOGGER.warn("Failed to export profile {}", profile, e);
        }
        return "{}";
    }

    public Path exportProfileFile(String profile) throws IOException {
        if (profile != null && profile.equals(activeProfile)) saveProfile(activeProfile);
        Path exports = configDir.resolve("exports");
        Files.createDirectories(exports);
        Path destination = exports.resolve(safeProfileName(profile) + ".json");
        String content = exportProfile(profile);
        Files.writeString(destination, content, StandardCharsets.UTF_8);
        return destination;
    }

    public boolean importProfileFile(String profile, String fileName) {
        String safeFile = safeProfileName(fileName);
        Path source = configDir.resolve("exports").resolve(safeFile.endsWith(".json") ? safeFile : safeFile + ".json").normalize();
        if (!source.startsWith(configDir.resolve("exports").normalize()) || !Files.isRegularFile(source)) return false;
        try {
            return importProfile(profile, Files.readString(source, StandardCharsets.UTF_8));
        } catch (IOException e) {
            PvPClient.LOGGER.warn("Failed to import profile file {}", source, e);
            return false;
        }
    }

    private static String safeProfileName(String profile) {
        return profile == null ? "profile" : profile.replaceAll("[^a-zA-Z0-9_.-]", "_");
    }

    public boolean importProfile(String profile, String json) {
        try {
            JsonObject parsed = GSON.fromJson(json, JsonObject.class);
            if (parsed == null || !parsed.isJsonObject()) return false;
            Files.createDirectories(profilesDir);
            Files.writeString(profilePath(profile), GSON.toJson(parsed), StandardCharsets.UTF_8);
            if (profile.equals(activeProfile)) loadProfile(profile);
            return true;
        } catch (IOException | RuntimeException e) {
            PvPClient.LOGGER.warn("Failed to import profile {}", profile, e);
            return false;
        }
    }

    private Path profilePath(String profile) {
        String safe = profile.replaceAll("[^a-zA-Z0-9_-]", "_");
        return profilesDir.resolve(safe + ".json");
    }

    private void saveProfile(String profile) {
        JsonObject root = new JsonObject();
        root.addProperty("profile", profile);
        root.addProperty("version", 1);

        JsonObject themeJson = new JsonObject();
        themeJson.addProperty("name", theme.getName());
        themeJson.addProperty("panelBackground", theme.getPanelBackground());
        themeJson.addProperty("panelBorder", theme.getPanelBorder());
        themeJson.addProperty("moduleBackground", theme.getModuleBackground());
        themeJson.addProperty("moduleBackgroundHover", theme.getModuleBackgroundHover());
        themeJson.addProperty("accentPrimary", theme.getAccentPrimary());
        themeJson.addProperty("accentSecondary", theme.getAccentSecondary());
        themeJson.addProperty("textPrimary", theme.getTextPrimary());
        themeJson.addProperty("textSecondary", theme.getTextSecondary());
        themeJson.addProperty("enabledDot", theme.getEnabledDot());
        themeJson.addProperty("disabledDot", theme.getDisabledDot());
        themeJson.addProperty("sliderFill", theme.getSliderFill());
        themeJson.addProperty("sliderTrack", theme.getSliderTrack());
        themeJson.addProperty("cornerRadius", theme.getCornerRadius());
        themeJson.addProperty("guiScale", theme.getGuiScale());
        root.add("theme", themeJson);

        JsonObject modulesJson = new JsonObject();
        for (Module module : PvPClient.getInstance().getModuleManager().getModules()) {
            JsonObject moduleJson = new JsonObject();
            moduleJson.addProperty("enabled", module.isEnabled());
            JsonObject settingsJson = new JsonObject();
            for (Setting<?> setting : module.getSettings()) {
                settingsJson.add(setting.getName(), setting.serialize());
            }
            moduleJson.add("settings", settingsJson);
            modulesJson.add(module.getName(), moduleJson);
        }
        root.add("modules", modulesJson);
        root.add("hud", HudManager.serializeLayout());

        try {
            Files.createDirectories(profilesDir);
            Files.writeString(profilePath(profile), GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            PvPClient.LOGGER.warn("Failed to save profile {}", profile, e);
        }
    }

    private void loadProfile(String profile) {
        Path path = profilePath(profile);
        if (!Files.exists(path)) {
            return;
        }
        try {
            String json = Files.readString(path, StandardCharsets.UTF_8);
            JsonObject root = GSON.fromJson(json, JsonObject.class);
            if (root == null) {
                return;
            }
            if (root.has("theme")) {
                JsonObject themeJson = root.getAsJsonObject("theme");
                theme.setName(getString(themeJson, "name", theme.getName()));
                theme.setPanelBackground(getInt(themeJson, "panelBackground", theme.getPanelBackground()));
                theme.setPanelBorder(getInt(themeJson, "panelBorder", theme.getPanelBorder()));
                theme.setModuleBackground(getInt(themeJson, "moduleBackground", theme.getModuleBackground()));
                theme.setModuleBackgroundHover(getInt(themeJson, "moduleBackgroundHover", theme.getModuleBackgroundHover()));
                theme.setAccentPrimary(getInt(themeJson, "accentPrimary", theme.getAccentPrimary()));
                theme.setAccentSecondary(getInt(themeJson, "accentSecondary", theme.getAccentSecondary()));
                theme.setTextPrimary(getInt(themeJson, "textPrimary", theme.getTextPrimary()));
                theme.setTextSecondary(getInt(themeJson, "textSecondary", theme.getTextSecondary()));
                theme.setEnabledDot(getInt(themeJson, "enabledDot", theme.getEnabledDot()));
                theme.setDisabledDot(getInt(themeJson, "disabledDot", theme.getDisabledDot()));
                theme.setSliderFill(getInt(themeJson, "sliderFill", theme.getSliderFill()));
                theme.setSliderTrack(getInt(themeJson, "sliderTrack", theme.getSliderTrack()));
                theme.setCornerRadius(getFloat(themeJson, "cornerRadius", theme.getCornerRadius()));
                theme.setGuiScale(getFloat(themeJson, "guiScale", theme.getGuiScale()));
            }
            if (root.has("modules")) {
                JsonObject modulesJson = root.getAsJsonObject("modules");
                for (Module module : PvPClient.getInstance().getModuleManager().getModules()) {
                    if (!modulesJson.has(module.getName())) {
                        continue;
                    }
                    JsonObject moduleJson = modulesJson.getAsJsonObject(module.getName());
                    if (moduleJson.has("settings")) {
                        JsonObject settingsJson = moduleJson.getAsJsonObject("settings");
                        for (Setting<?> setting : module.getSettings()) {
                            if (settingsJson.has(setting.getName())) {
                                JsonElement value = settingsJson.get(setting.getName());
                                try {
                                    setting.deserialize(value);
                                } catch (Exception e) {
                                    PvPClient.LOGGER.warn("Failed to load setting {}.{}", module.getName(), setting.getName(), e);
                                }
                            }
                        }
                    }
                    boolean enabled = moduleJson.has("enabled") && moduleJson.get("enabled").getAsBoolean();
                    if (enabled != module.isEnabled()) {
                        module.setEnabled(enabled);
                    }
                }
            }
            if (root.has("hud")) {
                HudManager.deserializeLayout(root.getAsJsonObject("hud"));
            }
        } catch (IOException | RuntimeException e) {
            PvPClient.LOGGER.warn("Failed to load profile {}", profile, e);
        }
    }

    private static String getString(JsonObject object, String key, String fallback) {
        return object.has(key) && object.get(key).isJsonPrimitive() ? object.get(key).getAsString() : fallback;
    }

    private static int getInt(JsonObject object, String key, int fallback) {
        return object.has(key) && object.get(key).isJsonPrimitive() ? object.get(key).getAsInt() : fallback;
    }

    private static float getFloat(JsonObject object, String key, float fallback) {
        return object.has(key) && object.get(key).isJsonPrimitive() ? object.get(key).getAsFloat() : fallback;
    }
}
