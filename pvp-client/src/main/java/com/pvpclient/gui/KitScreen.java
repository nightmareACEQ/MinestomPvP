package com.pvpclient.gui;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.kits.Kit;
import com.pvpclient.kits.TrainingSession;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Loadout catalogue and session tracker; it never changes server inventory. */
public final class KitScreen extends Screen {
    private int selected;
    private String draftName = "";
    private boolean naming;
    private TrainingSession active;
    private TrainingSession lastSession;
    private int lastHits, lastMisses;
    private long lastActionMs;
    public KitScreen() { super(Component.literal("Kits and Training")); }
    @Override public boolean shouldPause() { return false; }
    private List<Kit> kits() { return PvPClient.getInstance().getKitManager().getKits(); }

    @Override public void tick() {
        super.tick();
        if (active == null) return;
        CombatState state = CombatState.get();
        if (state.getTotalHits() > lastHits) { active.recordAttempt(Math.max(1, System.currentTimeMillis() - lastActionMs), true); lastHits = state.getTotalHits(); lastActionMs = System.currentTimeMillis(); }
        if (state.getTotalMisses() > lastMisses) { active.recordAttempt(Math.max(1, System.currentTimeMillis() - lastActionMs), false); lastMisses = state.getTotalMisses(); lastActionMs = System.currentTimeMillis(); }
    }

    @Override public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        Theme theme = PvPClient.getInstance().getConfigManager().getTheme();
        context.fill(0, 0, width, height, 0x52000000);
        int x = width / 2 - Math.min(250, width / 2 - 18), y = 32, w = Math.min(500, width - 36), h = height - 64;
        RenderUtil.drawRoundedRect(context, x, y, w, h, 9, theme.getPanelBackground());
        RenderUtil.drawText(context, font, "SMP Kits & Training", x + 14, y + 12, theme.getAccentPrimary());
        RenderUtil.drawText(context, font, "C capture current loadout · T start/finish training · Delete remove custom · Esc close", x + 14, y + 29, theme.getTextSecondary());
        List<Kit> list = kits(); int rowY = y + 52;
        for (int i = 0; i < list.size() && rowY < y + h - 110; i++) {
            Kit kit = list.get(i);
            RenderUtil.drawRoundedRect(context, x + 10, rowY, w - 20, 34, 5, i == selected ? theme.getModuleBackgroundHover() : theme.getModuleBackground());
            RenderUtil.drawText(context, font, kit.getName(), x + 18, rowY + 6, i == selected ? theme.getAccentPrimary() : theme.getTextPrimary());
            RenderUtil.drawText(context, font, clip(kit.getDescription(), 68) + " · " + kit.getItems().size() + " item types", x + 18, rowY + 19, theme.getTextSecondary());
            rowY += 38;
        }
        int infoY = y + h - 91;
        RenderUtil.drawRoundedRect(context, x + 10, infoY, w - 20, 74, 5, theme.getModuleBackground());
        if (naming) RenderUtil.drawText(context, font, "Name this loadout: " + draftName, x + 18, infoY + 10, theme.getAccentSecondary());
        else if (active != null) RenderUtil.drawText(context, font, "TRAINING · " + active.summary(), x + 18, infoY + 10, theme.getAccentSecondary());
        else if (lastSession != null) RenderUtil.drawText(context, font, "LAST SESSION · " + lastSession.summary(), x + 18, infoY + 10, theme.getAccentSecondary());
        else if (!list.isEmpty()) {
            Kit kit = list.get(Math.min(selected, list.size() - 1));
            RenderUtil.drawText(context, font, "Selected: " + kit.getName(), x + 18, infoY + 10, theme.getTextPrimary());
            RenderUtil.drawText(context, font, clip(kit.getItems().toString(), 75), x + 18, infoY + 27, theme.getTextSecondary());
        }
        RenderUtil.drawText(context, font, "Practice scenarios: sword combo, axe-shield, stunweb, wind-charge, mace, potion timing", x + 18, infoY + 48, theme.getTextSecondary());
        super.extractRenderState(context, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
        int top = 84; if (mouseY >= top) { selected = Math.max(0, (int) ((mouseY - top) / 38)); return true; }
        return super.mouseClicked(event, doubleClick);
    }
    @Override public boolean charTyped(CharacterEvent event) {
        char chr = (char) event.codepoint(); if (naming && !Character.isISOControl(chr)) { draftName += chr; return true; } return super.charTyped(event); }
    @Override public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (keyCode == InputConstants.KEY_ESCAPE) { if (active != null) { active.finish(); lastSession = active; active = null; } close(); return true; }
        if (naming) {
            if (keyCode == InputConstants.KEY_RETURN) { if (!draftName.isBlank()) PvPClient.getInstance().getKitManager().createKitFromCurrentLoadout(draftName.trim(), "Captured client inventory preset"); naming = false; draftName = ""; return true; }
            if (keyCode == InputConstants.KEY_BACKSPACE && !draftName.isEmpty()) draftName = draftName.substring(0, draftName.length()-1);
            return true;
        }
        if (keyCode == 67) { naming = true; draftName = ""; return true; }
        if (keyCode == 84) {
            if (active == null) { active = PvPClient.getInstance().getKitManager().startTraining("SMP combat practice"); lastHits = CombatState.get().getTotalHits(); lastMisses = CombatState.get().getTotalMisses(); lastActionMs = System.currentTimeMillis(); }
            else { active.finish(); lastSession = active; active = null; }
            return true;
        }
        if (keyCode == InputConstants.KEY_DELETE && !kits().isEmpty() && selected >= 0 && selected < kits().size()) { PvPClient.getInstance().getKitManager().removeKit(kits().get(selected)); selected = 0; return true; }
        return super.keyPressed(event);
    }
    private static String clip(String s, int n) { return s.length() > n ? s.substring(0, n-1) + "…" : s; }
}
