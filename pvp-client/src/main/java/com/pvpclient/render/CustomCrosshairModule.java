package com.pvpclient.render;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.ColorSetting;
import com.pvpclient.setting.ModeSetting;
import com.pvpclient.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

import java.util.List;

/** Configurable crosshair overlay; hides the vanilla crosshair only while enabled. */
public final class CustomCrosshairModule extends Module {
    private final ModeSetting shape = registerSetting(new ModeSetting("Shape", "Crosshair geometry", "Plus", List.of("Plus", "Dot", "Cross", "Ring")));
    private final NumberSetting size = registerSetting(new NumberSetting("Size", "Overall crosshair size", 7, 2, 18, 1));
    private final NumberSetting gap = registerSetting(new NumberSetting("Gap", "Distance from center", 3, 0, 10, 1));
    private final NumberSetting thickness = registerSetting(new NumberSetting("Thickness", "Line thickness", 1, 1, 4, 1));
    private final ColorSetting color = registerSetting(new ColorSetting("Color", "Crosshair ARGB color", 0xFFE879F9));
    public CustomCrosshairModule() { super("CustomCrosshair", "Draw a configurable crosshair overlay (vanilla crosshair remains enabled)", ModuleCategory.RENDER); }
    @Override protected void onTick(MinecraftClient client) { }
    public String getShape() { return shape.getValue(); }
    public int getSize() { return size.getInt(); }
    public int getGap() { return gap.getInt(); }
    public int getThickness() { return thickness.getInt(); }
    public int getColor() { return color.getValue(); }
}
