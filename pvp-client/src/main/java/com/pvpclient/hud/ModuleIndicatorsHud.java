package com.pvpclient.hud;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.module.Module;
import com.pvpclient.render.ModuleIndicatorsModule;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Arraylist-style enabled-module indicators (top-right by default).
 */
public class ModuleIndicatorsHud extends HudElement {
    public ModuleIndicatorsHud() {
        super("module_indicators", "Module Indicators", 500, 10);
    }

    @Override
    public boolean shouldRender() {
        ModuleIndicatorsModule module = module();
        return module != null && module.isEnabled();
    }

    @Override
    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer textRenderer = client.textRenderer;
        Theme theme = PvPClient.getInstance().getConfigManager().getTheme();
        ModuleIndicatorsModule module = module();
        if (module == null) {
            return;
        }

        List<Module> enabled = new ArrayList<>();
        for (Module candidate : PvPClient.getInstance().getModuleManager().getModules()) {
            if (candidate.isEnabled()) {
                enabled.add(candidate);
            }
        }
        enabled.sort(Comparator.comparingInt(candidate -> -textRenderer.getWidth(candidate.getName())));

        int lineHeight = (int) (9 * getScale()) + 3;
        int width = 0;
        for (Module candidate : enabled) {
            width = Math.max(width, textRenderer.getWidth(candidate.getName()) + 12);
        }
        int height = enabled.size() * lineHeight + 4;
        setSize(width, height);

        int y = getY();
        for (Module candidate : enabled) {
            RenderUtil.drawRoundedRect(context, getX(), y, width, lineHeight - 1, 4.0f, theme.getPanelBackground());
            RenderUtil.drawText(context, textRenderer, candidate.getName(), getX() + 6, y + 2, theme.getAccentPrimary());
            y += lineHeight;
        }
    }

    private ModuleIndicatorsModule module() {
        var module = PvPClient.getInstance().getModuleManager().getByName("ModuleIndicators");
        return module instanceof ModuleIndicatorsModule indicators ? indicators : null;
    }
}
