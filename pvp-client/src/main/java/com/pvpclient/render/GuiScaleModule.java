package com.pvpclient.render;

import com.pvpclient.PvPClient;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

/** Sets GUI drawing scale without modifying the user's Minecraft GUI-scale option. */
public final class GuiScaleModule extends Module {
    private final NumberSetting scale = registerSetting(new NumberSetting("Scale", "Client overlay scale", 1.0, 0.7, 1.5, 0.05));
    public GuiScaleModule() { super("GuiScale", "Overlay GUI scale multiplier", ModuleCategory.RENDER); }
    @Override protected void onTick(MinecraftClient client) {
        if (PvPClient.getInstance() != null && PvPClient.getInstance().getConfigManager() != null)
            PvPClient.getInstance().getConfigManager().getTheme().setGuiScale(scale.getFloat());
    }
}
