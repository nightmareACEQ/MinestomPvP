package com.pvpclient.hud;

import com.google.gson.JsonObject;
import com.pvpclient.PvPClient;
import com.pvpclient.config.ConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Owns every HUD element and renders them each frame. The HUD editor screen
 * drags elements around; layout is serialized into the active profile.
 */
public final class HudManager {
    private static final Map<String, HudElement> ELEMENTS = new LinkedHashMap<>();

    private HudManager() {
    }

    public static void register(HudElement element) {
        ELEMENTS.put(element.getId(), element);
    }

    public static List<HudElement> getElements() {
        return new ArrayList<>(ELEMENTS.values());
    }

    public static HudElement get(String id) {
        return ELEMENTS.get(id);
    }

    public static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        if (client.currentScreen != null && !(client.currentScreen instanceof com.pvpclient.gui.HudEditorScreen)) {
            return;
        }
        for (HudElement element : ELEMENTS.values()) {
            if (element.isVisible() && element.shouldRender()) {
                element.render(context);
            }
        }
    }

    public static JsonObject serializeLayout() {
        JsonObject root = new JsonObject();
        for (HudElement element : ELEMENTS.values()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("x", element.getX());
            entry.addProperty("y", element.getY());
            entry.addProperty("scale", element.getScale());
            entry.addProperty("visible", element.isVisible());
            root.add(element.getId(), entry);
        }
        return root;
    }

    public static void deserializeLayout(JsonObject root) {
        if (root == null) {
            return;
        }
        for (HudElement element : ELEMENTS.values()) {
            if (!root.has(element.getId())) {
                continue;
            }
            JsonObject entry = root.getAsJsonObject(element.getId());
            if (entry.has("x")) {
                element.setX(entry.get("x").getAsInt());
            }
            if (entry.has("y")) {
                element.setY(entry.get("y").getAsInt());
            }
            if (entry.has("scale")) {
                element.setScale(entry.get("scale").getAsFloat());
            }
            if (entry.has("visible")) {
                element.setVisible(entry.get("visible").getAsBoolean());
            }
        }
    }

    public static void markDirty() {
        ConfigManager config = PvPClient.getInstance().getConfigManager();
        if (config != null) {
            config.markDirty();
        }
    }
}
