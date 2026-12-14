package com.pvpclient.hud;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.misc.NotificationsModule;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.Deque;

/**
 * Stacked notification indicators (bottom-right by default). Small and subtle.
 */
public class NotificationsHud extends HudElement {
    public NotificationsHud() {
        super("notifications", "Notifications", 500, 400);
    }

    @Override
    public boolean shouldRender() {
        NotificationsModule module = module();
        return module != null && module.isEnabled() && !module.getNotifications().isEmpty();
    }

    @Override
    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer textRenderer = client.textRenderer;
        Theme theme = PvPClient.getInstance().getConfigManager().getTheme();
        NotificationsModule module = module();
        if (module == null) {
            return;
        }
        Deque<NotificationsModule.Notification> notifications = module.getNotifications();
        int lineHeight = 18;
        int width = 0;
        for (NotificationsModule.Notification notification : notifications) {
            width = Math.max(width, textRenderer.getWidth(notification.title() + ": " + notification.message()) + 16);
        }
        int height = notifications.size() * lineHeight + 4;
        setSize(width, height);

        int y = getY();
        for (NotificationsModule.Notification notification : notifications) {
            RenderUtil.drawRoundedRect(context, getX(), y, width, lineHeight - 2, 4.0f, theme.getPanelBackground());
            context.fill(getX() + 3, y + 4, getX() + 5, y + lineHeight - 6, notification.color());
            RenderUtil.drawText(context, textRenderer, notification.title() + ": " + notification.message(),
                    getX() + 9, y + 4, theme.getTextPrimary());
            y += lineHeight;
        }
    }

    private NotificationsModule module() {
        var module = PvPClient.getInstance().getModuleManager().getByName("Notifications");
        return module instanceof NotificationsModule notifications ? notifications : null;
    }
}
