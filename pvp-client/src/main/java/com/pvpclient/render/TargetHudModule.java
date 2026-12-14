package com.pvpclient.render;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.ColorSetting;
import com.pvpclient.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

/** Configuration for the compact target HUD. */
public final class TargetHudModule extends Module {
    private final NumberSetting width = registerSetting(new NumberSetting("Width", "HUD panel width", 148, 110, 260, 2));
    private final NumberSetting height = registerSetting(new NumberSetting("Height", "HUD panel height", 58, 42, 120, 2));
    private final ColorSetting accent = registerSetting(new ColorSetting("Accent", "Health-bar accent", 0xFFE879F9));
    private final BooleanSetting showArmor = registerSetting(new BooleanSetting("Show armor", "Draw target equipment icons", true));
    private final BooleanSetting showDistance = registerSetting(new BooleanSetting("Show distance", "Draw distance and status", true));

    public TargetHudModule() { super("TargetHud", "Compact target health, armor, distance and status panel", ModuleCategory.RENDER); }
    @Override protected void onTick(MinecraftClient client) { }
    public NumberSetting getWidth() { return width; }
    public NumberSetting getHeight() { return height; }
    public ColorSetting getAccent() { return accent; }
    public boolean showArmor() { return showArmor.getValue(); }
    public boolean showDistance() { return showDistance.getValue(); }
}
