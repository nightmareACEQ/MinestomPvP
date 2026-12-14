package com.pvpclient.render;

import com.pvpclient.gui.HudEditorScreen;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import net.minecraft.client.MinecraftClient;

/** Opens the live HUD positioning editor when enabled. */
public final class HudEditorModule extends Module {
    public HudEditorModule() { super("HudEditor", "Open live HUD positioning and scaling editor", ModuleCategory.RENDER); }
    @Override protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen == null || client.currentScreen instanceof HudEditorScreen || client.currentScreen instanceof com.pvpclient.gui.ClickGuiScreen) client.setScreen(new HudEditorScreen());
    }
    @Override protected void onTick(MinecraftClient client) {
        if (!(client.currentScreen instanceof HudEditorScreen)) setEnabled(false);
    }
}
