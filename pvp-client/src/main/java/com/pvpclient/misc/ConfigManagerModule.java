package com.pvpclient.misc;

import com.pvpclient.PvPClient;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.ModeSetting;
import com.pvpclient.setting.StringSetting;
import net.minecraft.client.MinecraftClient;

import java.util.List;

/** Explicit save/export/import action for active client profiles. */
public final class ConfigManagerModule extends Module {
    private final ModeSetting operation = registerSetting(new ModeSetting("Operation", "Action to run when enabled", "Export", List.of("Export", "Import")));
    private final StringSetting profile = registerSetting(new StringSetting("Profile", "Profile name to export or import", "default", 32));
    private final StringSetting fileName = registerSetting(new StringSetting("File", "JSON filename in config/pvpclient/exports (Import only)", "default", 48));
    private String status = "Ready";

    public ConfigManagerModule() { super("ConfigManager", "Save profiles and import/export JSON files", ModuleCategory.MISC); }
    @Override protected void onEnable() {
        var instance = PvPClient.getInstance();
        if (instance == null || instance.getConfigManager() == null) { status = "Config manager unavailable"; setEnabled(false); return; }
        var config = instance.getConfigManager();
        try {
            if (operation.is("Export")) {
                config.saveNow();
                var file = config.exportProfileFile(profile.getValue());
                status = "Exported " + file.getFileName();
            } else {
                boolean imported = config.importProfileFile(profile.getValue(), fileName.getValue());
                status = imported ? "Imported " + profile.getValue() : "Import failed; file must be in config/pvpclient/exports";
            }
        } catch (Exception e) {
            status = "Config operation failed: " + e.getClass().getSimpleName();
            com.pvpclient.PvPClient.LOGGER.warn("Profile operation failed", e);
        }
        setEnabled(false);
    }
    @Override protected void onTick(MinecraftClient client) { }
    public String status() { return status; }
    @Override public String getStatusText() { return status(); }
}
