package com.pvpclient.render;

import com.pvpclient.PvPClient;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.ColorSetting;
import net.minecraft.client.MinecraftClient;

/** Live accent-color override for the current theme. */
public final class ThemeColorsModule extends Module {
    private final ColorSetting primary = registerSetting(new ColorSetting("Primary", "Primary GUI accent ARGB", 0xFFE879F9));
    private final ColorSetting secondary = registerSetting(new ColorSetting("Secondary", "Secondary GUI accent ARGB", 0xFFC084FC));
    public ThemeColorsModule() { super("ThemeColors", "Edit primary and secondary GUI accent colors", ModuleCategory.RENDER); }
    @Override protected void onTick(MinecraftClient client) {
        if (PvPClient.getInstance() != null && PvPClient.getInstance().getConfigManager() != null) {
            var theme = PvPClient.getInstance().getConfigManager().getTheme();
            if (theme.getAccentPrimary() != primary.getValue() || theme.getAccentSecondary() != secondary.getValue()) {
                theme.setAccentPrimary(primary.getValue());
                theme.setAccentSecondary(secondary.getValue());
                PvPClient.getInstance().getConfigManager().markDirty();
            }
        }
    }
}
