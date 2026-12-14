package com.pvpclient.hud;

import net.minecraft.client.Minecraft;

import com.pvpclient.PvPClient;
import com.pvpclient.render.CustomCrosshairModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Configurable geometric crosshair overlay drawn at the center of the screen. */
public final class CustomCrosshairHud extends HudElement {
    public CustomCrosshairHud() { super("crosshair", "Custom Crosshair", 0, 0); }
    @Override public boolean shouldRender() {
        var client = PvPClient.getInstance();
        var module = client == null ? null : client.getModuleManager().getByName("CustomCrosshair");
        return module instanceof CustomCrosshairModule crosshair && crosshair.isEnabled();
    }
    @Override public void render(GuiGraphicsExtractor context) {
        var instance = PvPClient.getInstance();
        if (instance == null) return;
        var candidate = instance.getModuleManager().getByName("CustomCrosshair");
        if (!(candidate instanceof CustomCrosshairModule module)) return;
        int cx = Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2;
        int cy = Minecraft.getInstance().getWindow().getGuiScaledHeight() / 2;
        int color = module.getColor();
        int size = module.getSize();
        int gap = module.getGap();
        int thickness = module.getThickness();
        switch (module.getShape()) {
            case "Dot" -> context.fill(cx - thickness / 2, cy - thickness / 2, cx + (thickness + 1) / 2, cy + (thickness + 1) / 2, color);
            case "Ring" -> {
                for (int i = 0; i < thickness; i++) {
                    context.fill(cx - size, cy - size + i, cx + size + 1, cy - size + i + 1, color);
                    context.fill(cx - size, cy + size - i, cx + size + 1, cy + size - i + 1, color);
                    context.fill(cx - size + i, cy - size, cx - size + i + 1, cy + size + 1, color);
                    context.fill(cx + size - i, cy - size, cx + size - i + 1, cy + size + 1, color);
                }
            }
            case "Cross" -> {
                context.fill(cx - size, cy - thickness / 2, cx + size + 1, cy + (thickness + 1) / 2, color);
                context.fill(cx - thickness / 2, cy - size, cx + (thickness + 1) / 2, cy + size + 1, color);
            }
            default -> {
                context.fill(cx - size - gap, cy - thickness / 2, cx - gap, cy + (thickness + 1) / 2, color);
                context.fill(cx + gap + 1, cy - thickness / 2, cx + size + gap + 1, cy + (thickness + 1) / 2, color);
                context.fill(cx - thickness / 2, cy - size - gap, cx + (thickness + 1) / 2, cy - gap, color);
                context.fill(cx - thickness / 2, cy + gap + 1, cx + (thickness + 1) / 2, cy + size + gap + 1, color);
            }
        }
        setSize(1, 1); setX(cx); setY(cy);
    }
}
