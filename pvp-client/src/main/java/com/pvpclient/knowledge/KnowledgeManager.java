package com.pvpclient.knowledge;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import com.pvpclient.PvPClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

/**
 * Retrieval-based knowledge storage: seeded entries ship with the mod
 * (data/knowledge.json), user edits persist to config/pvpclient/knowledge.json.
 * Research repos/videos ship in data/research.json (verified — see docs/RESEARCH.md).
 */
public class KnowledgeManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final List<KnowledgeEntry> entries = new ArrayList<>();
    private final List<KnowledgeEntry> userEntries = new ArrayList<>();
    private final Set<String> removedSeedIds = new HashSet<>();
    private final List<ResearchRepo> repos = new ArrayList<>();
    private final List<ResearchVideo> videos = new ArrayList<>();
    private Path userKnowledgePath;

    public void init() {
        userKnowledgePath = FabricLoader.getInstance().getConfigDir().resolve("pvpclient").resolve("knowledge.json");
        loadSeedEntries();
        loadResearch();
        loadUserEntries();
    }

    private void loadSeedEntries() {
        List<KnowledgeEntry> seed = readResource("/data/knowledge.json", new TypeToken<List<KnowledgeEntry>>() {
        }.getType());
        if (seed != null) {
            entries.addAll(seed);
        }
    }

    private void loadResearch() {
        ResearchData data = readResource("/data/research.json", ResearchData.class);
        if (data != null) {
            if (data.repos != null) {
                repos.addAll(data.repos);
            }
            if (data.videos != null) {
                videos.addAll(data.videos);
            }
        }
    }

    private void loadUserEntries() {
        if (userKnowledgePath == null || !Files.exists(userKnowledgePath)) {
            return;
        }
        try {
            String json = Files.readString(userKnowledgePath, StandardCharsets.UTF_8);
            JsonElement root = GSON.fromJson(json, JsonElement.class);
            if (root != null && root.isJsonArray()) {
                // Backward compatibility with the early list-only user file format.
                List<KnowledgeEntry> oldFormat = GSON.fromJson(root, new TypeToken<List<KnowledgeEntry>>() { }.getType());
                if (oldFormat != null) userEntries.addAll(oldFormat);
            } else if (root != null && root.isJsonObject()) {
                JsonObject object = root.getAsJsonObject();
                if (object.has("entries")) {
                    List<KnowledgeEntry> loaded = GSON.fromJson(object.get("entries"), new TypeToken<List<KnowledgeEntry>>() { }.getType());
                    if (loaded != null) userEntries.addAll(loaded);
                }
                if (object.has("removedSeedIds")) {
                    for (JsonElement id : object.getAsJsonArray("removedSeedIds")) removedSeedIds.add(id.getAsString());
                }
            }
            entries.removeIf(entry -> removedSeedIds.contains(entry.getId()));
            for (KnowledgeEntry userEntry : userEntries) {
                entries.removeIf(entry -> userEntry.getId() != null && userEntry.getId().equals(entry.getId()));
                entries.add(userEntry);
            }
        } catch (Exception e) {
            PvPClient.LOGGER.warn("Failed to load user knowledge entries", e);
        }
    }

    private <T> T readResource(String path, java.lang.reflect.Type type) {
        try (InputStream stream = getClass().getResourceAsStream(path)) {
            if (stream == null) {
                return null;
            }
            String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            return GSON.fromJson(json, type);
        } catch (IOException e) {
            PvPClient.LOGGER.warn("Failed to read bundled resource {}", path, e);
            return null;
        }
    }

    public List<KnowledgeEntry> search(String query) {
        List<KnowledgeEntry> results = new ArrayList<>();
        for (KnowledgeEntry entry : entries) {
            if (entry.matches(query)) {
                results.add(entry);
            }
        }
        return results;
    }

    public List<KnowledgeEntry> getEntries() {
        return entries;
    }

    public List<ResearchRepo> getRepos() {
        return repos;
    }

    public List<ResearchVideo> getVideos() {
        return videos;
    }

    public List<ResearchVideo> searchVideos(String query) {
        List<ResearchVideo> results = new ArrayList<>();
        for (ResearchVideo video : videos) {
            if (video.matches(query)) {
                results.add(video);
            }
        }
        return results;
    }

    public void addEntry(KnowledgeEntry entry) {
        if (entry == null) return;
        removedSeedIds.remove(entry.getId());
        entries.removeIf(existing -> entry.getId() != null && entry.getId().equals(existing.getId()));
        userEntries.removeIf(existing -> entry.getId() != null && entry.getId().equals(existing.getId()));
        entries.add(entry);
        userEntries.add(entry);
        persistUserEntries();
    }

    public void removeEntry(KnowledgeEntry entry) {
        if (entry == null) return;
        entries.remove(entry);
        if (!userEntries.remove(entry) && entry.getId() != null) removedSeedIds.add(entry.getId());
        persistUserEntries();
    }

    public void addVideoToLibrary(ResearchVideo video) {
        video.setAddedToLibrary(true);
        KnowledgeEntry entry = new KnowledgeEntry(
                "video-" + Math.abs(video.getUrl().hashCode()),
                video.getTitle(),
                "Video",
                video.getSummary(),
                "1.21+",
                video.getMechanics(),
                video.getUrl(),
                "From YouTube research: " + video.getChannel() + ". Metadata/transcript notes only; video itself not watched.", 
                "2026-12-14");
        if (userEntries.stream().noneMatch(existing -> existing.getId().equals(entry.getId()))) {
            entries.add(entry);
            userEntries.add(entry);
            persistUserEntries();
        }
    }

    private void persistUserEntries() {
        if (userKnowledgePath == null) {
            return;
        }
        try {
            Files.createDirectories(userKnowledgePath.getParent());
            JsonObject root = new JsonObject();
            root.add("entries", GSON.toJsonTree(userEntries));
            JsonArray removed = new JsonArray();
            removedSeedIds.forEach(removed::add);
            root.add("removedSeedIds", removed);
            Files.writeString(userKnowledgePath, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            PvPClient.LOGGER.warn("Failed to persist knowledge entries", e);
        }
    }

    private static class ResearchData {
        List<ResearchRepo> repos;
        List<ResearchVideo> videos;
    }
}
