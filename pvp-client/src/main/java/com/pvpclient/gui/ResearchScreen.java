package com.pvpclient.gui;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.knowledge.ResearchRepo;
import com.pvpclient.knowledge.ResearchVideo;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Verified repository catalogue and curated video leads. Video notes are not watch claims. */
public final class ResearchScreen extends Screen {
    private String query = "";
    private int selected;
    private boolean videosTab;
    public ResearchScreen() { super(Component.literal("PvP Research")); }
    private List<ResearchRepo> repos() { return PvPClient.getInstance().getKnowledgeManager().getRepos().stream().filter(r -> query.isBlank() || (r.getName()+r.getPurpose()+r.getMechanics()).toLowerCase().contains(query.toLowerCase())).toList(); }
    private List<ResearchVideo> videos() { return PvPClient.getInstance().getKnowledgeManager().searchVideos(query); }

    @Override public void extractRenderState(GuiGraphicsExtractor context) {
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
        Theme theme = PvPClient.getInstance().getConfigManager().getTheme();
        context.fill(0, 0, width, height, 0x52000000);
        int x = width / 2 - Math.min(260, width / 2 - 18), y = 26, w = Math.min(520, width - 36), h = height - 52;
        RenderUtil.drawRoundedRect(context, x, y, w, h, 9, theme.getPanelBackground());
        RenderUtil.drawText(context, font, "PvP Research · " + (videosTab ? "YouTube leads" : "GitHub repositories"), x + 14, y + 12, theme.getAccentPrimary());
        RenderUtil.drawText(context, font, "Tab switch · type search · Enter open · A add video to knowledge · Esc close", x + 14, y + 30, theme.getTextSecondary());
        RenderUtil.drawText(context, font, "Search: " + query, x + 14, y + 44, theme.getTextSecondary());
        int rowY = y + 64;
        if (videosTab) {
            List<ResearchVideo> list = videos();
            for (int i = 0; i < list.size() && rowY < y + h - 100; i++) {
                ResearchVideo video = list.get(i);
                RenderUtil.drawRoundedRect(context, x + 10, rowY, w - 20, 38, 5, i == selected ? theme.getModuleBackgroundHover() : theme.getModuleBackground());
                RenderUtil.drawText(context, font, clip(video.getTitle(), 58), x + 18, rowY + 6, i == selected ? theme.getAccentPrimary() : theme.getTextPrimary());
                RenderUtil.drawText(context, font, clip(video.getChannel() + " · " + video.getTopic() + " · title/description notes only", 70), x + 18, rowY + 21, theme.getTextSecondary());
                rowY += 42;
            }
            if (!list.isEmpty()) {
                ResearchVideo v = list.get(Math.min(selected, list.size()-1));
                drawDetail(context, theme, x, y + h - 92, w, "Summary: " + v.getSummary() + " · Mechanics: " + v.getMechanics() + " · Timestamps: " + v.getTimestamps());
            }
        } else {
            List<ResearchRepo> list = repos();
            for (int i = 0; i < list.size() && rowY < y + h - 100; i++) {
                ResearchRepo repo = list.get(i);
                RenderUtil.drawRoundedRect(context, x + 10, rowY, w - 20, 38, 5, i == selected ? theme.getModuleBackgroundHover() : theme.getModuleBackground());
                RenderUtil.drawText(context, font, clip(repo.getName() + " · " + repo.getLicense(), 58), x + 18, rowY + 6, i == selected ? theme.getAccentPrimary() : theme.getTextPrimary());
                RenderUtil.drawText(context, font, clip(repo.getPurpose() + " · " + repo.getMinecraftVersions() + " · " + (repo.isMaintained() ? "maintained" : "archived/unmaintained"), 70), x + 18, rowY + 21, theme.getTextSecondary());
                rowY += 42;
            }
            if (!list.isEmpty()) {
                ResearchRepo r = list.get(Math.min(selected, list.size()-1));
                drawDetail(context, theme, x, y + h - 92, w, r.getUrl() + " · files: " + r.getRelevantFiles() + " · learn: " + r.getWhatToLearn());
            }
        }
        super.extractRenderState(context);
    }
    private void drawDetail(GuiGraphicsExtractor context, Theme theme, int x, int y, int w, String detail) {
        RenderUtil.drawRoundedRect(context, x + 10, y, w - 20, 78, 5, theme.getModuleBackground());
        String clipped = clip(detail, 86);
        RenderUtil.drawText(context, font, clipped, x + 18, y + 10, theme.getTextSecondary());
        RenderUtil.drawText(context, font, "Click or press Enter to open original source", x + 18, y + 31, theme.getAccentSecondary());
    }
    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
        selected = Math.max(0, (int) ((mouseY - 90) / 42)); openSelected(); return true;
    }
    @Override public boolean charTyped(CharacterEvent event) {
        char chr = (char) event.codepoint(); if (!Character.isISOControl(chr)) { query += chr; selected = 0; return true; } return super.charTyped(event); }
    @Override public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (keyCode == InputConstants.KEY_ESCAPE) { minecraft.gui.setScreen(null); return true; }
        if (keyCode == InputConstants.KEY_TAB) { videosTab = !videosTab; selected = 0; return true; }
        if (keyCode == InputConstants.KEY_BACKSPACE && !query.isEmpty()) { query = query.substring(0, query.length()-1); return true; }
        if (keyCode == InputConstants.KEY_RETURN) { openSelected(); return true; }
        if (keyCode == InputConstants.KEY_A && videosTab && !videos().isEmpty()) { PvPClient.getInstance().getKnowledgeManager().addVideoToLibrary(videos().get(Math.min(selected, videos().size()-1))); return true; }
        return super.keyPressed(event);
    }
    private void openSelected() {
        try {
            if (videosTab && !videos().isEmpty()) java.awt.Desktop.getDesktop().browse(java.net.URI.create(videos().get(Math.min(selected, videos().size()-1)).getUrl()));
            else if (!videosTab && !repos().isEmpty()) java.awt.Desktop.getDesktop().browse(java.net.URI.create(repos().get(Math.min(selected, repos().size()-1)).getUrl()));
        } catch (Exception e) { PvPClient.LOGGER.warn("Could not open research link", e); }
    }
    private static String clip(String s, int n) { if (s == null) return ""; return s.length() > n ? s.substring(0, n-1) + "…" : s; }
}
