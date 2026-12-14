package com.pvpclient.hud;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Local health HUD: health, absorption, armor points and hunger.
 */
public class PlayerHealthHud extends HudElement {
    public PlayerHealthHud() {
        super("player_health", "Player Health", 10, 300);
    }

    @Override
    public boolean shouldRender() {
        var client = PvPClient.getInstance();
        return MinecraftClient.getInstance().player != null && client != null
                && client.getModuleManager().getByName("PlayerInfo").isEnabled();
    }

    @Override
    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        TextRenderer textRenderer = client.textRenderer;
        Theme theme = PvPClient.getInstance().getConfigManager().getTheme();

        String health = String.format("HP %.1f / %.1f", player.getHealth(), player.getMaxHealth());
        String absorption = player.getAbsorptionAmount() > 0 ? String.format("  +%.1f Abs", player.getAbsorptionAmount()) : "";
        String armor = String.format("  Armor %d", player.getArmor());
        String label = health + absorption + armor;
        int width = textRenderer.getWidth(label) + 12;
        int height = 14;
        setSize(width, height);

        RenderUtil.drawRoundedRect(context, getX(), getY(), width, height, 5.0f, theme.getPanelBackground());
        int color = player.getHealth() <= 6.0f ? 0xFFF87171 : theme.getTextPrimary();
        RenderUtil.drawText(context, textRenderer, label, getX() + 6, getY() + 3, color);
    }
}
