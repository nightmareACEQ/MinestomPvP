package com.pvpclient.render;

import com.pvpclient.gui.HudEditorScreen;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import net.minecraft.client.Minecraft;

/** Opens the live HUD positioning editor when enabled. */
public final class HudEditorModule extends Module {
    public HudEditorModule() { super("HudEditor", "Open live HUD positioning and scaling editor", ModuleCategory.RENDER); }
    @Override protected void onEnable() {
        Minecraft client = Minecraft.getInstance();
        if (client.gui.screen() == null || client.gui.screen() instanceof HudEditorScreen || client.gui.screen() instanceof com.pvpclient.gui.ClickGuiScreen) client.gui.setScreen(new HudEditorScreen());
    }
    @Override protected void onTick(Minecraft client) {
        if (!(client.gui.screen() instanceof HudEditorScreen)) setEnabled(false);
    }
}
