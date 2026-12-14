package com.pvpclient.module;

import com.pvpclient.PvPClient;
import com.pvpclient.setting.KeybindSetting;
import com.pvpclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for every client module. Modules are real features with their own
 * settings, keybind and lifecycle — never placeholders.
 */
public abstract class Module {
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private final KeybindSetting keybind;
    private boolean enabled;
    private boolean expanded;
    private float expandAnimation;

    protected Module(String name, String description, ModuleCategory category) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.keybind = new KeybindSetting("Keybind", "Toggle key for " + name, GLFW.GLFW_KEY_UNKNOWN);
        registerSetting(keybind);
    }

    protected <T extends Setting<?>> T registerSetting(T setting) {
        settings.add(setting);
        return setting;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ModuleCategory getCategory() {
        return category;
    }

    public List<Setting<?>> getSettings() {
        return settings;
    }

    /** Optional concise live status displayed when the module row is expanded. */
    public String getStatusText() {
        return null;
    }

    public KeybindSetting getKeybind() {
        return keybind;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }

    public float getExpandAnimation() {
        return expandAnimation;
    }

    public void setExpandAnimation(float expandAnimation) {
        this.expandAnimation = expandAnimation;
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return;
        }
        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
        PvPClient.getInstance().getConfigManager().markDirty();
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    /** Called every client tick while the module is enabled. */
    protected void onTick(MinecraftClient client) {
    }

    /** Called once when the module is enabled. */
    protected void onEnable() {
    }

    /** Called once when the module is disabled. */
    protected void onDisable() {
    }

    /** Called on the render thread for HUD data providers. */
    public void tick(MinecraftClient client) {
        if (enabled) {
            onTick(client);
        }
    }

    public void resetSettingsToDefault() {
        for (Setting<?> setting : settings) {
            setting.resetToDefault();
        }
    }

    @Override
    public String toString() {
        return name;
    }
}
