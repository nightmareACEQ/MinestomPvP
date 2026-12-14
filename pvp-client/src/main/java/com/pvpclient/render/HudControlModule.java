package com.pvpclient.render;

import com.pvpclient.hud.HudElement;
import com.pvpclient.hud.HudManager;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

/** Reusable control for independently enabling a registered HUD element. */
public class HudControlModule extends Module {
    private final String elementId;
    private final NumberSetting scale = registerSetting(new NumberSetting("Scale", "HUD element scale", 1.0, 0.5, 2.5, 0.1));
    private String status = "HUD element not registered";

    protected HudControlModule(String name, String description, String elementId) {
        super(name, description, ModuleCategory.RENDER);
        this.elementId = elementId;
    }

    @Override
    protected void onEnable() {
        HudElement element = HudManager.get(elementId);
        if (element != null) element.setVisible(true);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        HudElement element = HudManager.get(elementId);
        if (element == null) { status = "HUD element not registered"; return; }
        element.setScale(scale.getFloat());
        status = "Visible · " + element.getX() + ", " + element.getY();
    }

    @Override
    protected void onDisable() {
        HudElement element = HudManager.get(elementId);
        if (element != null) element.setVisible(false);
    }

    public String status() { return status; }
    @Override public String getStatusText() { return status(); }
}
