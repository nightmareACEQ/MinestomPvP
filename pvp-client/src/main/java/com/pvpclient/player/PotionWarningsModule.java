package com.pvpclient.player;

import com.pvpclient.combat.PvPClientNotifications;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.potion.PotionTracker;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

import java.util.HashSet;
import java.util.Set;

/** Subtle one-shot countdown alerts with independent thresholds for core PvP effects. */
public final class PotionWarningsModule extends Module {
    private final NumberSetting strength = registerSetting(new NumberSetting("Strength warning", "Strength warning seconds", 15, 0, 120, 1));
    private final NumberSetting speed = registerSetting(new NumberSetting("Speed warning", "Speed warning seconds", 15, 0, 120, 1));
    private final NumberSetting resistance = registerSetting(new NumberSetting("Resistance warning", "Resistance warning seconds", 12, 0, 120, 1));
    private final NumberSetting fireResistance = registerSetting(new NumberSetting("Fire Resistance warning", "Fire Resistance warning seconds", 12, 0, 120, 1));
    private final NumberSetting regeneration = registerSetting(new NumberSetting("Regeneration warning", "Regeneration warning seconds", 8, 0, 120, 1));
    private final NumberSetting absorption = registerSetting(new NumberSetting("Absorption warning", "Absorption warning seconds", 8, 0, 120, 1));
    private final NumberSetting other = registerSetting(new NumberSetting("Other warning", "Fallback warning seconds", 10, 0, 120, 1));
    private final BooleanSetting notifyWhenExpired = registerSetting(new BooleanSetting("Notify on expiry", "Also notify when a tracked effect expires", false));
    private final Set<String> warned = new HashSet<>();

    public PotionWarningsModule() { super("PotionWarnings", "Per-effect potion expiration warnings", ModuleCategory.PLAYER); }
    @Override protected void onTick(MinecraftClient client) {
        for (PotionTracker.EffectInfo effect : PotionTracker.get().getCurrentEffects()) {
            int threshold = threshold(effect.displayName());
            if (threshold <= 0) continue;
            if (effect.durationSeconds() <= threshold && warned.add(effect.key())) {
                var notifications = PvPClientNotifications.get();
                if (notifications != null) notifications.notifyCombat("Potion low", effect.displayName() + " expires in " + effect.formattedDuration());
            }
        }
        for (String key : PotionTracker.get().drainNewlyExpired()) {
            if (warned.remove(key) && notifyWhenExpired.getValue()) {
                var notifications = PvPClientNotifications.get();
                if (notifications != null) notifications.notifyCombat("Potion expired", PotionTracker.displayName(key));
            } else warned.remove(key);
        }
    }
    private int threshold(String name) {
        return switch (name) {
            case "Strength" -> strength.getInt(); case "Speed" -> speed.getInt(); case "Resistance" -> resistance.getInt();
            case "Fire Resistance" -> fireResistance.getInt(); case "Regeneration" -> regeneration.getInt(); case "Absorption" -> absorption.getInt(); default -> other.getInt();
        };
    }
}
