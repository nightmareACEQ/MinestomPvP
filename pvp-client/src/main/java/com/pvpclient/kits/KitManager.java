package com.pvpclient.kits;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.pvpclient.PvPClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kit presets (Netherite/Diamond armor + weapons, cobwebs, wind charges,
 * pearls, potions, mace) and training-session storage.
 */
public class KitManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final List<Kit> kits = new ArrayList<>();
    private final List<TrainingSession> sessions = new ArrayList<>();
    private Path userKitsPath;

    public void init() {
        userKitsPath = FabricLoader.getInstance().getConfigDir().resolve("pvpclient").resolve("kits.json");
        loadSeedKits();
        loadUserKits();
    }

    private void loadSeedKits() {
        try (InputStream stream = getClass().getResourceAsStream("/data/kits.json")) {
            if (stream == null) {
                return;
            }
            String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            List<Kit> seed = GSON.fromJson(json, new TypeToken<List<Kit>>() {
            }.getType());
            if (seed != null) {
                kits.addAll(seed);
            }
        } catch (IOException e) {
            PvPClient.LOGGER.warn("Failed to load seed kits", e);
        }
    }

    private void loadUserKits() {
        if (userKitsPath == null || !Files.exists(userKitsPath)) {
            return;
        }
        try {
            String json = Files.readString(userKitsPath, StandardCharsets.UTF_8);
            List<Kit> user = GSON.fromJson(json, new TypeToken<List<Kit>>() {
            }.getType());
            if (user != null) {
                // User file is a complete snapshot, including bundled presets after first edit.
                kits.clear();
                kits.addAll(user);
            }
        } catch (IOException e) {
            PvPClient.LOGGER.warn("Failed to load user kits", e);
        }
    }

    public List<Kit> getKits() {
        return kits;
    }

    public Kit getKit(String name) {
        for (Kit kit : kits) {
            if (kit.getName().equalsIgnoreCase(name)) {
                return kit;
            }
        }
        return null;
    }

    public void addKit(Kit kit) {
        kits.add(kit);
        persistUserKits();
    }

    public void removeKit(Kit kit) {
        kits.remove(kit);
        persistUserKits();
    }

    public Kit createKitFromCurrentLoadout(String name, String description) {
        Map<String, Integer> items = new LinkedHashMap<>();
        var client = net.minecraft.client.Minecraft.getInstance();
        if (client.player != null) {
            var inventory = client.player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                var stack = inventory.getItem(i);
                if (!stack.isEmpty()) {
                    String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                    items.put(id, stack.getCount());
                }
            }
        }
        Kit kit = new Kit(name, description, items);
        addKit(kit);
        return kit;
    }

    public TrainingSession startTraining(String scenario) {
        TrainingSession session = new TrainingSession(scenario);
        sessions.add(session);
        return session;
    }

    public List<TrainingSession> getSessions() {
        return sessions;
    }

    public TrainingSession latestSession(String scenario) {
        TrainingSession latest = null;
        for (TrainingSession session : sessions) {
            if (session.getScenario().equalsIgnoreCase(scenario)) {
                latest = session;
            }
        }
        return latest;
    }

    private void persistUserKits() {
        if (userKitsPath == null) {
            return;
        }
        try {
            Files.createDirectories(userKitsPath.getParent());
            Files.writeString(userKitsPath, GSON.toJson(kits), StandardCharsets.UTF_8);
        } catch (IOException e) {
            PvPClient.LOGGER.warn("Failed to persist kits", e);
        }
    }
}
