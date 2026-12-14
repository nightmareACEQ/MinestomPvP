package com.pvpclient.misc;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.setting.StringSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Subtle notification system: small stacked indicators (never giant center-screen
 * titles), optional sounds, per-category toggles.
 */
public class NotificationsModule extends Module {
    private static final SoundEvent NOTIFY_SOUND = SoundEvent.of(Identifier.fromNamespaceAndPath("minecraft", "ui.button.click"));
    private static final SoundEvent WARNING_SOUND = SoundEvent.of(Identifier.fromNamespaceAndPath("minecraft", "block.note_block.bass"));

    private final BooleanSetting showModuleToggles = registerSetting(
            new BooleanSetting("Module toggles", "Notify when modules are enabled/disabled", true));
    private final BooleanSetting showPotionWarnings = registerSetting(
            new BooleanSetting("Potion warnings", "Notify when potion effects are about to expire", true));
    private final BooleanSetting showCombatEvents = registerSetting(
            new BooleanSetting("Combat events", "Notify about stun slams, traps and combo milestones", true));
    private final BooleanSetting playSounds = registerSetting(
            new BooleanSetting("Play sounds", "Play subtle sounds with notifications", true));
    private final NumberSetting maxVisible = registerSetting(
            new NumberSetting("Max visible", "Maximum stacked notifications", 4, 1, 8, 1));
    private final NumberSetting durationSeconds = registerSetting(
            new NumberSetting("Duration", "Seconds each notification stays visible", 4, 1, 15, 0.5));
    private final StringSetting prefix = registerSetting(
            new StringSetting("Prefix", "Component shown before every notification", "PvPClient", 32));

    private final Deque<Notification> notifications = new ArrayDeque<>();

    public record Notification(String title, String message, int color, long createdMs) {
        public boolean expired(long nowMs, long durationMs) {
            return nowMs - createdMs > durationMs;
        }
    }

    public NotificationsModule() {
        super("Notifications", "Subtle stacked notifications with optional sounds", ModuleCategory.MISC);
    }

    public void notify(String title, String message, int color, boolean warning) {
        notifications.addLast(new Notification(title, message, color, System.currentTimeMillis()));
        while (notifications.size() > maxVisible.getInt()) {
            notifications.removeFirst();
        }
        Minecraft client = Minecraft.getInstance();
        if (playSounds.getValue() && client.player != null) {
            client.player.playSound(warning ? WARNING_SOUND : NOTIFY_SOUND, 0.4f, warning ? 0.8f : 1.0f);
        }
        if (client.player != null) {
            client.player.sendSystemMessage(Component.literal("[" + prefix.getValue() + "] " + title + ": " + message));
        }
    }

    public void notifyModuleToggle(String moduleName, boolean enabled) {
        if (showModuleToggles.getValue()) {
            notify(moduleName, enabled ? "Enabled" : "Disabled", enabled ? 0xFF4ADE80 : 0xFFF87171, false);
        }
    }

    public void notifyPotion(String effectName, String message) {
        if (showPotionWarnings.getValue()) {
            notify(effectName, message, 0xFFFBBF24, true);
        }
    }

    public void notifyCombat(String title, String message) {
        if (showCombatEvents.getValue()) {
            notify(title, message, 0xFFE879F9, false);
        }
    }

    public Deque<Notification> getNotifications() {
        long now = System.currentTimeMillis();
        long durationMs = (long) (durationSeconds.getValue() * 1000);
        notifications.removeIf(notification -> notification.expired(now, durationMs));
        return notifications;
    }

    @Override public String getStatusText() { return getNotifications().size() + " active notifications"; }

    public BooleanSetting getShowPotionWarnings() {
        return showPotionWarnings;
    }

    public BooleanSetting getPlaySounds() {
        return playSounds;
    }
}
