package com.pvpclient.hud;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.CombatUtil;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/**
 * Combat statistics HUD: combo, hits, accuracy, session time, fall distance.
 */
public class CombatStatsHud extends HudElement {
    public CombatStatsHud() {
        super("combat_stats", "Combat Stats", 10, 390);
    }

    @Override
    public boolean shouldRender() {
        var client = PvPClient.getInstance();
        return MinecraftClient.getInstance().player != null && client != null
                && client.getModuleManager().getByName("CombatIndicators").isEnabled();
    }

    @Override
    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer textRenderer = client.textRenderer;
        Theme theme = PvPClient.getInstance().getConfigManager().getTheme();
        CombatState state = CombatState.get();

        int total = state.getTotalHits() + state.getTotalMisses();
        double accuracy = total == 0 ? 0.0 : (double) state.getTotalHits() / total * 100.0;
        java.util.List<String> lineList = new java.util.ArrayList<>(java.util.List.of(
                "Combo " + state.getComboHits() + " (best " + state.getBestCombo() + ")",
                "Hits " + state.getTotalHits() + "  Acc " + String.format("%.0f%%", accuracy),
                "Fall " + String.format("%.1f", state.getFallDistance()) + "  " + CombatUtil.formatDurationMs(state.getSessionDurationMs())
        ));
        var modules = PvPClient.getInstance().getModuleManager();
        var cobwebDetect = modules.getByName("CobwebDetect");
        if (cobwebDetect != null && cobwebDetect.isEnabled() && cobwebDetect instanceof com.pvpclient.combat.CobwebDetectModule detect)
            lineList.add(detect.summary());
        var cobwebVisualize = modules.getByName("CobwebVisualize");
        if (cobwebVisualize != null && cobwebVisualize.isEnabled() && cobwebVisualize instanceof com.pvpclient.combat.CobwebVisualizeModule visualize)
            lineList.add(visualize.summary());
        var stunwebAnalysis = modules.getByName("StunwebAnalysis");
        if (stunwebAnalysis != null && stunwebAnalysis.isEnabled() && stunwebAnalysis instanceof com.pvpclient.combat.StunwebAnalysisModule analysis)
            lineList.add(analysis.summary());
        for (String indicatorName : new String[]{"MaceIndicators", "WindChargeIndicators", "StunSlamTiming"}) {
            var indicator = modules.getByName(indicatorName);
            if (indicator != null && indicator.isEnabled() && indicator.getStatusText() != null && lineList.size() < 7)
                lineList.add(indicator.getStatusText());
        }
        String[] lines = lineList.toArray(String[]::new);
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, textRenderer.getWidth(line) + 12);
        }
        int height = lines.length * 10 + 6;
        setSize(width, height);

        RenderUtil.drawRoundedRect(context, getX(), getY(), width, height, 5.0f, theme.getPanelBackground());
        int y = getY() + 3;
        for (String line : lines) {
            RenderUtil.drawText(context, textRenderer, line, getX() + 6, y, theme.getTextPrimary());
            y += 10;
        }
    }
}
