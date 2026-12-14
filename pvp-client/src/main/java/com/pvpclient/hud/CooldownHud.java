package com.pvpclient.hud;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Attack cooldown indicator: progress bar + percentage, color shifts when full.
 */
public class CooldownHud extends HudElement {
    public CooldownHud() {
        super("cooldown", "Cooldown", 10, 360);
    }

    @Override
    public boolean shouldRender() {
        var client = com.pvpclient.PvPClient.getInstance();
        return MinecraftClient.getInstance().player != null && client != null
                && client.getModuleManager().getByName("AttackCooldown").isEnabled();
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

        float progress = player.getAttackCooldownProgress(0.5f);
        String label = String.format("Cooldown %d%%", Math.round(progress * 100));
        int width = textRenderer.getWidth(label) + 12;
        int height = 16;
        setSize(width, height);

        RenderUtil.drawRoundedRect(context, getX(), getY(), width, height, 5.0f, theme.getPanelBackground());
        int barX = getX() + 6;
        int barY = getY() + 10;
        int barWidth = width - 12;
        context.fill(barX, barY, barX + barWidth, barY + 3, 0xFF2A2A36);
        int fill = (int) (barWidth * progress);
        if (fill > 0) {
            context.fill(barX, barY, barX + fill, barY + 3, progress >= 1.0f ? 0xFF4ADE80 : theme.getAccentPrimary());
        }
        RenderUtil.drawText(context, textRenderer, label, getX() + 6, getY() + 2, theme.getTextPrimary());
    }
}
