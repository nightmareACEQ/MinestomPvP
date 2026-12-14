package com.pvpclient.gui;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.knowledge.KnowledgeEntry;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.time.LocalDate;
import java.util.List;

/** Searchable knowledge reference with lightweight add/remove actions. */
public final class KnowledgeScreen extends Screen {
    private String query = "";
    private String draft = "";
    private boolean creating;
    private KnowledgeEntry editingEntry;
    private int selected;
    public KnowledgeScreen() { super(Component.literal("PvP Knowledge")); }
    @Override public boolean shouldPause() { return false; }
    private List<KnowledgeEntry> results() { return PvPClient.getInstance().getKnowledgeManager().search(query); }

    @Override public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        Theme theme = PvPClient.getInstance().getConfigManager().getTheme();
        context.fill(0, 0, width, height, 0x52000000);
        int x = width / 2 - Math.min(260, width / 2 - 18), y = 28, w = Math.min(520, width - 36), h = height - 56;
        RenderUtil.drawRoundedRect(context, x, y, w, h, 9, theme.getPanelBackground());
        RenderUtil.drawText(context, font, "PvP Knowledge", x + 14, y + 12, theme.getAccentPrimary());
        RenderUtil.drawText(context, font, "Search: " + (query.isEmpty() ? "type to filter" : query), x + 14, y + 30, theme.getTextSecondary());
        RenderUtil.drawText(context, font, "N add · E edit selected · Delete remove · Enter save · Esc close", x + 14, y + 44, theme.getTextSecondary());
        List<KnowledgeEntry> list = results();
        int rowY = y + 66;
        for (int i = 0; i < list.size() && rowY < y + h - 105; i++) {
            KnowledgeEntry entry = list.get(i);
            int color = i == selected ? theme.getModuleBackgroundHover() : theme.getModuleBackground();
            RenderUtil.drawRoundedRect(context, x + 10, rowY, w - 20, 30, 5, color);
            RenderUtil.drawText(context, font, clip(entry.getMechanic(), 50), x + 18, rowY + 5, i == selected ? theme.getAccentPrimary() : theme.getTextPrimary());
            RenderUtil.drawText(context, font, clip(entry.getCategory() + " · " + entry.getMinecraftVersion() + " · verified " + entry.getLastVerified(), 65), x + 18, rowY + 17, theme.getTextSecondary());
            rowY += 34;
        }
        int infoY = y + h - 95;
        if (creating) {
            RenderUtil.drawRoundedRect(context, x + 10, infoY, w - 20, 76, 5, theme.getModuleBackground());
            RenderUtil.drawText(context, font, "New/edit entry (mechanic | explanation):", x + 18, infoY + 8, theme.getAccentSecondary());
            RenderUtil.drawText(context, font, clip(draft, 72), x + 18, infoY + 25, theme.getTextPrimary());
            RenderUtil.drawText(context, font, "Source, version, research notes can be expanded in the data file.", x + 18, infoY + 43, theme.getTextSecondary());
        } else if (!list.isEmpty()) {
            KnowledgeEntry entry = list.get(Math.max(0, Math.min(selected, list.size() - 1)));
            RenderUtil.drawRoundedRect(context, x + 10, infoY, w - 20, 76, 5, theme.getModuleBackground());
            RenderUtil.drawText(context, font, clip(entry.getExplanation(), 76), x + 18, infoY + 8, theme.getTextPrimary());
            RenderUtil.drawText(context, font, clip("Settings: " + entry.getRelevantSettings(), 76), x + 18, infoY + 26, theme.getTextSecondary());
            RenderUtil.drawText(context, font, clip("Sources: " + entry.getSourceLinks(), 76), x + 18, infoY + 44, theme.getTextSecondary());
        }
        super.extractRenderState(context, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
        int x = width / 2 - Math.min(260, width / 2 - 18), y = 94;
        if (mouseX >= x && mouseX <= width - x) { selected = Math.max(0, (int) ((mouseY - y) / 34)); return true; }
        return super.mouseClicked(event, doubleClick);
    }
    @Override public boolean charTyped(CharacterEvent event) {
        char chr = (char) event.codepoint();
        if (Character.isISOControl(chr)) return super.charTyped(event);
        if (creating) draft += chr; else query += chr;
        selected = 0; return true;
    }
    @Override public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (keyCode == InputConstants.KEY_ESCAPE) { close(); return true; }
        if (keyCode == InputConstants.KEY_N && !creating) { creating = true; editingEntry = null; draft = ""; return true; }
        if (keyCode == InputConstants.KEY_E && !creating && !results().isEmpty()) { editingEntry = results().get(Math.min(selected, results().size()-1)); draft = editingEntry.getMechanic() + " | " + editingEntry.getExplanation(); creating = true; return true; }
        if (keyCode == InputConstants.KEY_BACKSPACE) { if (creating && !draft.isEmpty()) draft = draft.substring(0, draft.length()-1); else if (!query.isEmpty()) query = query.substring(0, query.length()-1); return true; }
        if (keyCode == InputConstants.KEY_DELETE && !creating && !results().isEmpty()) { PvPClient.getInstance().getKnowledgeManager().removeEntry(results().get(Math.min(selected, results().size()-1))); selected = 0; return true; }
        if (keyCode == InputConstants.KEY_RETURN && creating) { saveDraft(); return true; }
        return super.keyPressed(event);
    }
    private void saveDraft() {
        String[] parts = draft.split("\\|", 2);
        if (parts.length > 0 && !parts[0].isBlank()) {
            KnowledgeEntry entry = editingEntry != null ? editingEntry : new KnowledgeEntry("user-" + System.nanoTime(), parts[0].trim(), "User note", "", "1.21.1", "", "", "User-authored note", LocalDate.now().toString());
            entry.setMechanic(parts[0].trim());
            entry.setExplanation(parts.length > 1 ? parts[1].trim() : "");
            entry.setLastVerified(LocalDate.now().toString());
            if (editingEntry != null) PvPClient.getInstance().getKnowledgeManager().removeEntry(editingEntry);
            PvPClient.getInstance().getKnowledgeManager().addEntry(entry);
        }
        creating = false; editingEntry = null; draft = "";
    }
    private static String clip(String text, int max) { if (text == null) return ""; return text.length() > max ? text.substring(0, max - 1) + "…" : text; }
}
