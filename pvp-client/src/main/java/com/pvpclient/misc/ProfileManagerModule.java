package com.pvpclient.misc;

import com.pvpclient.PvPClient;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.StringSetting;
import net.minecraft.client.MinecraftClient;

/** Profile switch action; profile path sanitization is enforced by ConfigManager. */
public final class ProfileManagerModule extends Module {
    private final StringSetting profileName = registerSetting(new StringSetting("Profile", "Profile to activate", "default", 32));
    private String status = "default";
    public ProfileManagerModule() { super("ProfileManager", "Switch between saved client configuration profiles", ModuleCategory.MISC); }
    @Override protected void onEnable() {
        var instance = PvPClient.getInstance();
        if (instance != null && instance.getConfigManager() != null) {
            String safe = profileName.getValue().trim();
            if (!safe.isBlank()) {
                instance.getConfigManager().switchProfile(safe);
                status = "Active: " + instance.getConfigManager().getActiveProfile();
            } else status = "Profile name cannot be empty";
        }
        setEnabled(false);
    }
    @Override protected void onTick(MinecraftClient client) { }
    public String status() { return status; }
    @Override public String getStatusText() { return status(); }
}
