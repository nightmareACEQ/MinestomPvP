package com.pvpclient.gui;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.hud.HudElement;
import com.pvpclient.hud.HudManager;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Live editor: drag elements, mouse-wheel resize, right-click visibility, R resets layout. */
public final class HudEditorScreen extends Screen {
    private HudElement selected;
    private int dragX, dragY;
    private boolean dragging;
    public HudEditorScreen() { super(Component.literal("PvPClient HUD Editor")); }
    @Override public boolean shouldPause() { return false; }

    @Override public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        Theme theme = PvPClient.getInstance().getConfigManager().getTheme();
        context.fill(0, 0, width, height, 0x30000000);
        RenderUtil.drawRoundedRect(context, 10, 10, 250, 42, 7, theme.getPanelBackground());
        RenderUtil.drawText(context, font, "HUD Editor · drag to move · wheel to resize", 20, 18, theme.getTextPrimary());
        RenderUtil.drawText(context, font, "Right-click toggle · R reset · Esc close", 20, 32, theme.getTextSecondary());
        for (HudElement element : HudManager.getElements()) {
            if (!element.isVisible()) continue;
            int w = Math.max(32, element.width()); int h = Math.max(16, element.getHeight());
            int color = element == selected ? theme.getAccentPrimary() : 0xA0FFFFFF;
            context.fill(element.getX() - 2, element.getY() - 2, element.getX() + w + 2, element.getY() + h + 2, 0x25000000);
            context.fill(element.getX() - 1, element.getY() - 1, element.getX() + w + 1, element.getY(), color);
            context.fill(element.getX() - 1, element.getY() + h, element.getX() + w + 1, element.getY() + h + 1, color);
            context.fill(element.getX() - 1, element.getY(), element.getX(), element.getY() + h, color);
            context.fill(element.getX() + w, element.getY(), element.getX() + w + 1, element.getY() + h, color);
            RenderUtil.drawText(context, font, element.getDisplayName(), element.getX(), Math.max(0, element.getY() - 12), theme.getTextPrimary());
        }
        super.extractRenderState(context, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
        for (HudElement element : HudManager.getElements()) {
            if (element.contains(mouseX, mouseY)) {
                selected = element;
                if (button == 1) { element.setVisible(false); HudManager.markDirty(); return true; }
                if (button == 0) { dragX = (int) mouseX - element.getX(); dragY = (int) mouseY - element.getY(); dragging = true; return true; }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        double mouseX = event.x(), mouseY = event.y();
        if (dragging && selected != null) {
            selected.setX(Math.max(0, Math.min(width - 20, (int) mouseX - dragX)));
            selected.setY(Math.max(0, Math.min(height - 20, (int) mouseY - dragY)));
            HudManager.markDirty(); return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) { dragging = false; return super.mouseReleased(event); }
    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (selected != null) { selected.setScale(selected.getScale() + (verticalAmount > 0 ? 0.1f : -0.1f)); HudManager.markDirty(); return true; }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }
    @Override public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (keyCode == InputConstants.KEY_ESCAPE) { close(); return true; }
        if (keyCode == InputConstants.KEY_R) { int x = 20; int y = 20; for (HudElement element : HudManager.getElements()) { element.setX(x); element.setY(y); x += 10; y += 12; } HudManager.markDirty(); return true; }
        return super.keyPressed(event);
    }
}
