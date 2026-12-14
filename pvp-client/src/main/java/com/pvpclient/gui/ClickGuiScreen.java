package com.pvpclient.gui;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.*;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Five compact category columns, translucent and sized to follow the supplied reference. */
public final class ClickGuiScreen extends Screen {
    private record Hit(int x, int y, int w, int h, Module module, Setting<?> setting) { }
    private final Map<ModuleCategory, Integer> scroll = new EnumMap<>(ModuleCategory.class);
    private final List<Hit> hits = new ArrayList<>();
    private String search = "";
    private StringSetting editingString;
    private KeybindSetting binding;

    public ClickGuiScreen() { super(Component.literal("PvPClient ClickGUI")); for (ModuleCategory c : ModuleCategory.values()) scroll.put(c, 0); }

    @Override public void extractRenderState(GuiGraphicsExtractor context) {
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
        Theme theme = PvPClient.getInstance().getConfigManager().getTheme();
        float scale = theme.getGuiScale();
        context.fill(0, 0, width, height, 0x35000000);
        int panelGap = 8;
        int panelWidth = Math.min(Math.round(166 * scale), (width - 30 - panelGap * 4) / 5);
        int panelHeight = Math.min(Math.round(330 * scale), Math.max(200, height / 2));
        int total = panelWidth * 5 + panelGap * 4;
        int left = (width - total) / 2;
        int top = Math.max(24, (height - panelHeight) / 2 - 4);
        int header = 28;
        int rowHeight = 19;
        hits.clear();
        for (ModuleCategory category : ModuleCategory.values()) {
            int index = category.ordinal();
            int x = left + index * (panelWidth + panelGap);
            drawPanel(context, theme, x, top, panelWidth, panelHeight, category, header, rowHeight, mouseX, mouseY);
        }
        int searchW = 190;
        int sx = (width - searchW) / 2;
        RenderUtil.drawRoundedRect(context, sx, Math.max(8, top - 29), searchW, 20, 6, theme.getPanelBackground());
        RenderUtil.drawText(context, font, "⌕ " + (search.isEmpty() ? "Search modules…" : search), sx + 8, Math.max(8, top - 29) + 6, search.isEmpty() ? theme.getTextSecondary() : theme.getTextPrimary());
        int navY = Math.min(height - 24, top + panelHeight + 10);
        String[] nav = {"Knowledge", "Kits", "Research"};
        int buttonW = 72;
        int start = (width - nav.length * (buttonW + 5)) / 2;
        for (int i = 0; i < nav.length; i++) {
            int x = start + i * (buttonW + 5);
            RenderUtil.drawRoundedRect(context, x, navY, buttonW, 18, 5, theme.getPanelBackground());
            RenderUtil.drawText(context, font, nav[i], x + 7, navY + 5, theme.getAccentPrimary());
        }
        int themeX = width - 164;
        int themeY = height - 88;
        RenderUtil.drawShadow(context, themeX, themeY, 154, 78, 8);
        RenderUtil.drawRoundedRect(context, themeX, themeY, 154, 78, 8, theme.getPanelBackground());
        RenderUtil.drawRoundedBorder(context, themeX, themeY, 154, 78, 8, theme.getPanelBorder());
        RenderUtil.drawText(context, font, "• Themes", themeX + 10, themeY + 9, theme.getTextPrimary());
        String activeTheme = PvPClient.getInstance().getConfigManager().getTheme().getName();
        RenderUtil.drawText(context, font, "■  " + activeTheme + "  · click to cycle", themeX + 12, themeY + 29, theme.getAccentPrimary());
        context.fill(themeX + 116, themeY + 25, themeX + 136, themeY + 45, theme.getAccentPrimary());
        context.fill(themeX + 138, themeY + 25, themeX + 148, themeY + 45, theme.getAccentSecondary());
        RenderUtil.drawText(context, font, "Pink · Purple · Rose · Cyan", themeX + 10, themeY + 57, theme.getTextSecondary());
        super.extractRenderState(context);
    }

    private void drawPanel(GuiGraphicsExtractor context, Theme theme, int x, int y, int w, int h, ModuleCategory category, int header, int rowHeight, int mx, int my) {
        RenderUtil.drawShadow(context, x, y, w, h, 9);
        RenderUtil.drawRoundedRect(context, x, y, w, h, 9, theme.getPanelBackground());
        RenderUtil.drawRoundedBorder(context, x, y, w, h, 9, theme.getPanelBorder());
        String title = category.getIcon() + " " + category.getDisplayName();
        RenderUtil.drawCenteredText(context, font, title, x + w / 2, y + 10, theme.getTextPrimary());
        context.fill(x + 1, y + header, x + w - 1, y + header + 1, theme.getAccentSecondary() & 0x44FFFFFF);
        int rowY = y + header + 5;
        int bottom = y + h - 6;
        List<Module> modules = PvPClient.getInstance().getModuleManager().getByCategory(category);
        List<Module> filtered = modules.stream().filter(m -> search.isBlank() || m.getName().toLowerCase().contains(search.toLowerCase()) || m.getDescription().toLowerCase().contains(search.toLowerCase())).toList();
        int offset = scroll.get(category);
        int cursor = rowY;
        for (int i = offset; i < filtered.size() && cursor + rowHeight <= bottom; i++) {
            Module module = filtered.get(i);
            boolean hover = RenderUtil.isHovered(mx, my, x + 6, cursor, w - 12, rowHeight - 1);
            RenderUtil.drawRoundedRect(context, x + 6, cursor, w - 12, rowHeight - 1, 5, hover ? theme.getModuleBackgroundHover() : theme.getModuleBackground());
            int labelColor = module.isEnabled() ? theme.getAccentPrimary() : theme.getTextSecondary();
            String label = module.getName().length() > 18 ? module.getName().substring(0, 17) + "…" : module.getName();
            RenderUtil.drawCenteredText(context, font, label, x + w / 2, cursor + 5, labelColor);
            context.fill(x + w - 16, cursor + 8, x + w - 12, cursor + 12, module.isEnabled() ? theme.getEnabledDot() : theme.getDisabledDot());
            hits.add(new Hit(x + 6, cursor, w - 12, rowHeight - 1, module, null));
            cursor += rowHeight;
            if (module.isExpanded()) {
                String status = module.getStatusText();
                if (status != null && !status.isBlank() && cursor + 14 <= bottom) {
                    String compactStatus = (status.length() > 24 ? status.substring(0, 23) + "…" : status);
                    RenderUtil.drawText(context, font, compactStatus, x + 10, cursor + 3, theme.getTextSecondary());
                    cursor += 14;
                }
                for (Setting<?> setting : module.getSettings()) {
                    if (cursor + 15 > bottom) break;
                    drawSetting(context, theme, setting, x + 9, cursor, w - 18);
                    hits.add(new Hit(x + 9, cursor, w - 18, 14, module, setting));
                    cursor += 15;
                }
            }
        }
        String count = filtered.size() + " modules";
        RenderUtil.drawText(context, font, count, x + 8, y + h - 14, theme.getTextSecondary());
    }

    private void drawSetting(GuiGraphicsExtractor context, Theme theme, Setting<?> setting, int x, int y, int w) {
        String name = setting.getName();
        String value;
        if (setting instanceof BooleanSetting b) value = b.getValue() ? "ON" : "OFF";
        else if (setting instanceof NumberSetting n) value = String.format("%.2f", n.getValue());
        else if (setting instanceof ModeSetting m) value = m.getValue();
        else if (setting instanceof ColorSetting c) value = String.format("#%08X", c.getValue());
        else if (setting instanceof KeybindSetting k) value = binding == k ? "Press key…" : RenderUtil.keyName(k.getValue());
        else if (setting instanceof StringSetting s) value = (editingString == s ? "› " : "") + s.getValue();
        else value = String.valueOf(setting.getValue());
        String label = name + ": " + value;
        if (label.length() > 30) label = label.substring(0, 29) + "…";
        RenderUtil.drawText(context, font, label, x, y + 3, theme.getTextSecondary());
        if (setting instanceof NumberSetting n) {
            int trackY = y + 12; int trackW = w - 2;
            context.fill(x, trackY, x + trackW, trackY + 2, theme.getSliderTrack());
            float fraction = (float) ((n.getValue() - n.getMin()) / Math.max(0.001, n.getMax() - n.getMin()));
            context.fill(x, trackY, x + (int) (trackW * fraction), trackY + 2, theme.getSliderFill());
        }
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
        int panelHeight = Math.min(330, Math.max(200, height / 2));
        int top = Math.max(24, (height - panelHeight) / 2 - 4);
        int navY = Math.min(height - 24, top + panelHeight + 10);
        int navStart = (width - 3 * 77) / 2;
        if (mouseY >= height - 88 && mouseY <= height - 10 && mouseX >= width - 164 && mouseX <= width - 10) {
            var manager = PvPClient.getInstance().getModuleManager();
            var module = manager.getByName("ThemeManager");
            if (module instanceof com.pvpclient.misc.ThemeManagerModule themes) themes.cyclePreset();
            return true;
        }
        if (mouseY >= navY && mouseY <= navY + 20 && mouseX >= navStart && mouseX <= navStart + 3 * 77) {
            int selected = (int) ((mouseX - navStart) / 77);
            if (selected == 0) { minecraft.gui.setScreen(new KnowledgeScreen()); return true; }
            if (selected == 1) { minecraft.gui.setScreen(new KitScreen()); return true; }
            if (selected == 2) { minecraft.gui.setScreen(new ResearchScreen()); return true; }
        }
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit hit = hits.get(i);
            if (!RenderUtil.isHovered(mouseX, mouseY, hit.x, hit.y, hit.w, hit.h)) continue;
            if (hit.setting != null) { interactSetting(hit.setting, mouseX, hit.x, hit.w); return true; }
            if (button == 1) hit.module.setExpanded(!hit.module.isExpanded());
            else if (button == 0) hit.module.toggle();
            return true;
        }
        if (button == 0 && mouseY < 35) { search = ""; editingString = null; }
        return super.mouseClicked(event, doubleClick);
    }

    private void interactSetting(Setting<?> setting, double mouseX, int x, int w) {
        if (setting instanceof BooleanSetting b) b.toggle();
        else if (setting instanceof NumberSetting n) {
            double fraction = Math.max(0, Math.min(1, (mouseX - x) / w));
            n.setValue(n.getMin() + (n.getMax() - n.getMin()) * fraction);
        } else if (setting instanceof ModeSetting m) m.cycle();
        else if (setting instanceof ColorSetting c) {
            int[] colors = {0xFFE879F9, 0xFFA855F7, 0xFFFB7185, 0xFF22D3EE, 0xFF34D399, 0xFFFBBF24};
            int index = 0; for (int i = 0; i < colors.length; i++) if (colors[i] == c.getValue()) index = i;
            c.setValue(colors[(index + 1) % colors.length]);
        } else if (setting instanceof KeybindSetting k) binding = k;
        else if (setting instanceof StringSetting s) editingString = s;
        if (PvPClient.getInstance() != null) PvPClient.getInstance().getConfigManager().markDirty();
    }

    @Override public boolean charTyped(CharacterEvent event) {
        char chr = (char) event.codepoint();
        if (editingString != null && !Character.isISOControl(chr)) { editingString.setValue(editingString.getValue() + chr); markDirty(); return true; }
        if (binding == null && !Character.isISOControl(chr)) { search += chr; return true; }
        return super.charTyped(event);
    }

    @Override public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (binding != null) { binding.setValue(keyCode); binding = null; markDirty(); return true; }
        if (keyCode == InputConstants.KEY_ESCAPE) { if (editingString != null) { editingString = null; return true; } minecraft.gui.setScreen(null); return true; }
        if (keyCode == InputConstants.KEY_BACKSPACE) {
            if (editingString != null && !editingString.getValue().isEmpty()) editingString.setValue(editingString.getValue().substring(0, editingString.getValue().length() - 1));
            else if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
            return true;
        }
        if (keyCode == InputConstants.KEY_TAB) { minecraft.gui.setScreen(new KnowledgeScreen()); return true; }
        if (keyCode == InputConstants.KEY_R) {
            for (Module module : PvPClient.getInstance().getModuleManager().getModules()) {
                if (module.isExpanded()) module.resetSettingsToDefault();
            }
            markDirty(); return true;
        }
        return super.keyPressed(event);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int gap = 8; int panelW = Math.min(166, (width - 30 - gap * 4) / 5); int total = panelW * 5 + gap * 4; int left = (width - total) / 2;
        int idx = (int) ((mouseX - left) / (panelW + gap));
        if (idx >= 0 && idx < 5) { ModuleCategory c = ModuleCategory.values()[idx]; int current = scroll.get(c); int max = Math.max(0, PvPClient.getInstance().getModuleManager().getByCategory(c).size() - 4); scroll.put(c, Math.max(0, Math.min(max, current + (verticalAmount < 0 ? 1 : -1)))); return true; }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private void markDirty() { if (PvPClient.getInstance() != null) PvPClient.getInstance().getConfigManager().markDirty(); }
}
