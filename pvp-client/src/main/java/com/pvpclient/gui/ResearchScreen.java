package com.pvpclient.gui;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.knowledge.ResearchRepo;
import com.pvpclient.knowledge.ResearchVideo;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import java.util.List;

/** Verified repository catalogue and curated video leads. Video notes are not watch claims. */
public final class ResearchScreen extends Screen {
    private String query = "";
    private int selected;
    private boolean videosTab;
    public ResearchScreen() { super(Component.literal("PvP Research")); }
    @Override public boolean shouldPause() { return false; }
    private List<ResearchRepo> repos() { return PvPClient.getInstance().getKnowledgeManager().getRepos().stream().filter(r -> query.isBlank() || (r.getName()+r.getPurpose()+r.getMechanics()).toLowerCase().contains(query.toLowerCase())).toList(); }
    private List<ResearchVideo> videos() { return PvPClient.getInstance().getKnowledgeManager().searchVideos(query); }

    @Override public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        Theme theme = PvPClient.getInstance().getConfigManager().getTheme();
        context.fill(0, 0, width, height, 0x52000000);
        int x = width / 2 - Math.min(260, width / 2 - 18), y = 26, w = Math.min(520, width - 36), h = height - 52;
        RenderUtil.drawRoundedRect(context, x, y, w, h, 9, theme.getPanelBackground());
        RenderUtil.drawText(context, textRenderer, "PvP Research · " + (videosTab ? "YouTube leads" : "GitHub repositories"), x + 14, y + 12, theme.getAccentPrimary());
        RenderUtil.drawText(context, textRenderer, "Tab switch · type search · Enter open · A add video to knowledge · Esc close", x + 14, y + 30, theme.getTextSecondary());
        RenderUtil.drawText(context, textRenderer, "Search: " + query, x + 14, y + 44, theme.getTextSecondary());
        int rowY = y + 64;
        if (videosTab) {
            List<ResearchVideo> list = videos();
            for (int i = 0; i < list.size() && rowY < y + h - 100; i++) {
                ResearchVideo video = list.get(i);
                RenderUtil.drawRoundedRect(context, x + 10, rowY, w - 20, 38, 5, i == selected ? theme.getModuleBackgroundHover() : theme.getModuleBackground());
                RenderUtil.drawText(context, textRenderer, clip(video.getTitle(), 58), x + 18, rowY + 6, i == selected ? theme.getAccentPrimary() : theme.getTextPrimary());
                RenderUtil.drawText(context, textRenderer, clip(video.getChannel() + " · " + video.getTopic() + " · title/description notes only", 70), x + 18, rowY + 21, theme.getTextSecondary());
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
                RenderUtil.drawText(context, textRenderer, clip(repo.getName() + " · " + repo.getLicense(), 58), x + 18, rowY + 6, i == selected ? theme.getAccentPrimary() : theme.getTextPrimary());
                RenderUtil.drawText(context, textRenderer, clip(repo.getPurpose() + " · " + repo.getMinecraftVersions() + " · " + (repo.isMaintained() ? "maintained" : "archived/unmaintained"), 70), x + 18, rowY + 21, theme.getTextSecondary());
                rowY += 42;
            }
            if (!list.isEmpty()) {
                ResearchRepo r = list.get(Math.min(selected, list.size()-1));
                drawDetail(context, theme, x, y + h - 92, w, r.getUrl() + " · files: " + r.getRelevantFiles() + " · learn: " + r.getWhatToLearn());
            }
        }
        super.render(context, mouseX, mouseY, delta);
    }
    private void drawDetail(GuiGraphics context, Theme theme, int x, int y, int w, String detail) {
        RenderUtil.drawRoundedRect(context, x + 10, y, w - 20, 78, 5, theme.getModuleBackground());
        String clipped = clip(detail, 86);
        RenderUtil.drawText(context, textRenderer, clipped, x + 18, y + 10, theme.getTextSecondary());
        RenderUtil.drawText(context, textRenderer, "Click or press Enter to open original source", x + 18, y + 31, theme.getAccentSecondary());
    }
    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        selected = Math.max(0, (int) ((mouseY - 90) / 42)); openSelected(); return true;
    }
    @Override public boolean charTyped(char chr, int modifiers) { if (!Character.isISOControl(chr)) { query += chr; selected = 0; return true; } return super.charTyped(chr, modifiers); }
    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) { close(); return true; }
        if (keyCode == 258) { videosTab = !videosTab; selected = 0; return true; }
        if (keyCode == 259 && !query.isEmpty()) { query = query.substring(0, query.length()-1); return true; }
        if (keyCode == 257) { openSelected(); return true; }
        if (keyCode == 65 && videosTab && !videos().isEmpty()) { PvPClient.getInstance().getKnowledgeManager().addVideoToLibrary(videos().get(Math.min(selected, videos().size()-1))); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    private void openSelected() {
        try {
            if (videosTab && !videos().isEmpty()) Util.getOperatingSystem().open(videos().get(Math.min(selected, videos().size()-1)).getUrl());
            else if (!videosTab && !repos().isEmpty()) Util.getOperatingSystem().open(repos().get(Math.min(selected, repos().size()-1)).getUrl());
        } catch (Exception e) { PvPClient.LOGGER.warn("Could not open research link", e); }
    }
    private static String clip(String s, int n) { if (s == null) return ""; return s.length() > n ? s.substring(0, n-1) + "…" : s; }
}
