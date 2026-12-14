package com.pvpclient.player;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.ModeSetting;
import com.pvpclient.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Per-effect timer filtering and sorting configuration. */
public final class PotionTimerModule extends Module {
    private final NumberSetting defaultWarning = registerSetting(new NumberSetting("Default warning", "Default effect warning threshold in seconds", 15, 0, 120, 1));
    private final NumberSetting strengthWarning = registerSetting(new NumberSetting("Strength warning", "Strength timer warning threshold in seconds", 15, 0, 120, 1));
    private final NumberSetting speedWarning = registerSetting(new NumberSetting("Speed warning", "Speed timer warning threshold in seconds", 15, 0, 120, 1));
    private final NumberSetting resistanceWarning = registerSetting(new NumberSetting("Resistance warning", "Resistance timer warning threshold in seconds", 12, 0, 120, 1));
    private final NumberSetting fireResistanceWarning = registerSetting(new NumberSetting("Fire Resistance warning", "Fire Resistance timer warning threshold in seconds", 12, 0, 120, 1));
    private final NumberSetting regenerationWarning = registerSetting(new NumberSetting("Regeneration warning", "Regeneration timer warning threshold in seconds", 8, 0, 120, 1));
    private final NumberSetting absorptionWarning = registerSetting(new NumberSetting("Absorption warning", "Absorption timer warning threshold in seconds", 8, 0, 120, 1));
    private final ModeSetting sortMode = registerSetting(new ModeSetting("Sort", "Potion timer ordering", "Soonest", List.of("Soonest", "Longest", "Alphabetical")));
    private final BooleanSetting showHarmful = registerSetting(new BooleanSetting("Show harmful", "Include harmful active effects", true));
    private final BooleanSetting showBeneficial = registerSetting(new BooleanSetting("Show beneficial", "Include beneficial active effects", true));
    private final BooleanSetting showStrength = registerSetting(new BooleanSetting("Show Strength", "Include Strength effects", true));
    private final BooleanSetting showSpeed = registerSetting(new BooleanSetting("Show Speed", "Include Speed effects", true));
    private final BooleanSetting showResistance = registerSetting(new BooleanSetting("Show Resistance", "Include Resistance effects", true));
    private final BooleanSetting showFireResistance = registerSetting(new BooleanSetting("Show Fire Resistance", "Include Fire Resistance effects", true));
    private final BooleanSetting showRegeneration = registerSetting(new BooleanSetting("Show Regeneration", "Include Regeneration effects", true));
    private final BooleanSetting showAbsorption = registerSetting(new BooleanSetting("Show Absorption", "Include Absorption effects", true));
    private final Map<String, Boolean> visibility = new ConcurrentHashMap<>();
    private final Map<String, Integer> warningOverrides = new ConcurrentHashMap<>();
    public PotionTimerModule() { super("PotionTimer", "Compact timer HUD for active potion effects", ModuleCategory.RENDER); }
    @Override protected void onTick(MinecraftClient client) { }
    public boolean isEffectVisible(String key) {
        Boolean custom = visibility.get(key);
        if (custom != null) return custom;
        return switch (key) {
            case "effect.minecraft.strength" -> showStrength.getValue();
            case "effect.minecraft.speed" -> showSpeed.getValue();
            case "effect.minecraft.resistance" -> showResistance.getValue();
            case "effect.minecraft.fire_resistance" -> showFireResistance.getValue();
            case "effect.minecraft.regeneration" -> showRegeneration.getValue();
            case "effect.minecraft.absorption" -> showAbsorption.getValue();
            default -> true;
        };
    }
    public void setEffectVisible(String key, boolean visible) { visibility.put(key, visible); }
    public int getWarningThresholdSeconds(String key) {
        Integer override = warningOverrides.get(key);
        if (override != null) return override;
        return switch (key) {
            case "effect.minecraft.strength" -> strengthWarning.getInt();
            case "effect.minecraft.speed" -> speedWarning.getInt();
            case "effect.minecraft.resistance" -> resistanceWarning.getInt();
            case "effect.minecraft.fire_resistance" -> fireResistanceWarning.getInt();
            case "effect.minecraft.regeneration" -> regenerationWarning.getInt();
            case "effect.minecraft.absorption" -> absorptionWarning.getInt();
            default -> defaultWarning.getInt();
        };
    }
    public void setWarningThresholdSeconds(String key, int seconds) { warningOverrides.put(key, Math.max(0, Math.min(120, seconds))); }
    public String getSortMode() { return sortMode.getValue(); }
    public boolean showHarmful() { return showHarmful.getValue(); }
    public boolean showBeneficial() { return showBeneficial.getValue(); }
}
