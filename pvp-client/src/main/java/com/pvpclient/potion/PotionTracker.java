package com.pvpclient.potion;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectCategory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tracks active potion effects and detects expirations. Used by the potion
 * warning system and the potion timer HUD.
 */
public final class PotionTracker {
    private static final PotionTracker INSTANCE = new PotionTracker();

    public static PotionTracker get() {
        return INSTANCE;
    }

    public record EffectInfo(String key, String displayName, int amplifier, int durationTicks, boolean harmful) {
        public int durationSeconds() {
            return durationTicks / 20;
        }

        public String formattedDuration() {
            int seconds = durationSeconds();
            return String.format("%d:%02d", seconds / 60, seconds % 60);
        }
    }

    private final Map<String, Long> firstSeenMs = new LinkedHashMap<>();
    private final Map<String, Integer> lastDurationTicks = new LinkedHashMap<>();
    private final List<String> newlyExpired = new ArrayList<>();
    private List<EffectInfo> currentEffects = List.of();

    public void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            currentEffects = List.of();
            return;
        }
        Collection<StatusEffectInstance> effects = player.getStatusEffects();
        List<EffectInfo> infos = new ArrayList<>();
        Map<String, Integer> seen = new LinkedHashMap<>();
        for (StatusEffectInstance instance : effects) {
            String key = instance.getTranslationKey();
            String display = displayName(key);
            infos.add(new EffectInfo(key, display, instance.getAmplifier(), instance.getDuration(),
                    instance.getEffectType().value().getCategory() == StatusEffectCategory.HARMFUL));
            seen.put(key, instance.getDuration());
            firstSeenMs.putIfAbsent(key, System.currentTimeMillis());
        }
        for (String key : new ArrayList<>(lastDurationTicks.keySet())) {
            if (!seen.containsKey(key)) {
                newlyExpired.add(key);
                firstSeenMs.remove(key);
            }
        }
        lastDurationTicks.clear();
        lastDurationTicks.putAll(seen);
        currentEffects = infos;
    }

    public List<EffectInfo> getCurrentEffects() {
        return currentEffects;
    }

    public List<String> drainNewlyExpired() {
        List<String> expired = new ArrayList<>(newlyExpired);
        newlyExpired.clear();
        return expired;
    }

    public long getFirstSeenMs(String key) {
        return firstSeenMs.getOrDefault(key, System.currentTimeMillis());
    }

    public static String displayName(String translationKey) {
        return switch (translationKey) {
            case "effect.minecraft.speed" -> "Speed";
            case "effect.minecraft.slowness" -> "Slowness";
            case "effect.minecraft.haste" -> "Haste";
            case "effect.minecraft.mining_fatigue" -> "Mining Fatigue";
            case "effect.minecraft.strength" -> "Strength";
            case "effect.minecraft.instant_health" -> "Instant Health";
            case "effect.minecraft.instant_damage" -> "Instant Damage";
            case "effect.minecraft.jump_boost" -> "Jump Boost";
            case "effect.minecraft.nausea" -> "Nausea";
            case "effect.minecraft.regeneration" -> "Regeneration";
            case "effect.minecraft.resistance" -> "Resistance";
            case "effect.minecraft.fire_resistance" -> "Fire Resistance";
            case "effect.minecraft.water_breathing" -> "Water Breathing";
            case "effect.minecraft.invisibility" -> "Invisibility";
            case "effect.minecraft.blindness" -> "Blindness";
            case "effect.minecraft.night_vision" -> "Night Vision";
            case "effect.minecraft.hunger" -> "Hunger";
            case "effect.minecraft.weakness" -> "Weakness";
            case "effect.minecraft.poison" -> "Poison";
            case "effect.minecraft.wither" -> "Wither";
            case "effect.minecraft.health_boost" -> "Health Boost";
            case "effect.minecraft.absorption" -> "Absorption";
            case "effect.minecraft.saturation" -> "Saturation";
            case "effect.minecraft.glowing" -> "Glowing";
            case "effect.minecraft.levitation" -> "Levitation";
            case "effect.minecraft.luck" -> "Luck";
            case "effect.minecraft.unluck" -> "Unluck";
            case "effect.minecraft.slow_falling" -> "Slow Falling";
            case "effect.minecraft.conduit_power" -> "Conduit Power";
            case "effect.minecraft.dolphins_grace" -> "Dolphin's Grace";
            case "effect.minecraft.bad_omen" -> "Bad Omen";
            case "effect.minecraft.hero_of_the_village" -> "Hero of the Village";
            case "effect.minecraft.darkness" -> "Darkness";
            case "effect.minecraft.trial_omen" -> "Trial Omen";
            case "effect.minecraft.raid_omen" -> "Raid Omen";
            case "effect.minecraft.wind_charged" -> "Wind Charged";
            case "effect.minecraft.weaving" -> "Weaving";
            case "effect.minecraft.oozing" -> "Oozing";
            case "effect.minecraft.infested" -> "Infested";
            default -> translationKey.replace("effect.minecraft.", "").replace('_', ' ');
        };
    }
}
