package com.pvpclient.combat;

import com.pvpclient.PvPClient;
import com.pvpclient.misc.NotificationsModule;

/**
 * Safe accessor for the Notifications module (avoids hard coupling).
 */
public final class PvPClientNotifications {
    private PvPClientNotifications() {
    }

    public static NotificationsModule get() {
        if (PvPClient.getInstance() == null) {
            return null;
        }
        var module = PvPClient.getInstance().getModuleManager().getByName("Notifications");
        return module instanceof NotificationsModule notifications && notifications.isEnabled() ? notifications : null;
    }
}
