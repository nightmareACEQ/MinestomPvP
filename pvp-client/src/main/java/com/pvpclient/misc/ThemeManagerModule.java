package com.pvpclient.misc;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.ModeSetting;
import net.minecraft.client.MinecraftClient;

import java.util.List;

/** One-shot theme preset selection; custom colors remain available in ThemeColors. */
public final class ThemeManagerModule extends Module {
    private final ModeSetting preset = registerSetting(new ModeSetting("Preset", "Built-in theme palette", "Pink", Theme.presetNames()));
    private String applied = "";
    public ThemeManagerModule() { super("ThemeManager", "Apply one of the built-in dark GUI themes", ModuleCategory.MISC); }
    @Override protected void onEnable() { applied = ""; applyPreset(); }
    @Override protected void onTick(MinecraftClient client) { applyPreset(); }
    public void cyclePreset() {
        Theme current = PvPClient.getInstance().getConfigManager().getTheme();
        int currentIndex = Theme.presetNames().indexOf(current.getName());
        preset.setIndex((currentIndex + 1 + Theme.presetNames().size()) % Theme.presetNames().size());
        applied = "";
        applyPreset();
        PvPClient.getInstance().getConfigManager().markDirty();
    }
    private void applyPreset() {
        if (!preset.getValue().equals(applied) && PvPClient.getInstance() != null && PvPClient.getInstance().getConfigManager() != null) {
            PvPClient.getInstance().getConfigManager().setTheme(Theme.preset(preset.getValue()));
            applied = preset.getValue();
        }
    }
    public String getPreset() { return preset.getValue(); }
}
