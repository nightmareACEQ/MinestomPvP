package com.pvpclient.player;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.potion.PotionTracker;
import com.pvpclient.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;

/** Tracks effect inventory and exposes compact status for the player panel. */
public final class EffectTrackerModule extends Module {
    private final BooleanSetting includeHarmful = registerSetting(new BooleanSetting("Include harmful", "Count harmful effects in the report", true));
    private int beneficialCount;
    private int harmfulCount;
    private String summary = "No effects";
    public EffectTrackerModule() { super("EffectTracker", "Active effect count and remaining-time summary", ModuleCategory.PLAYER); }
    @Override protected void onTick(MinecraftClient client) {
        beneficialCount = 0; harmfulCount = 0;
        for (var effect : PotionTracker.get().getCurrentEffects()) {
            if (effect.harmful()) harmfulCount++; else beneficialCount++;
        }
        summary = "Effects " + beneficialCount + " beneficial" + (includeHarmful.getValue() ? " · " + harmfulCount + " harmful" : "");
        if (!PotionTracker.get().getCurrentEffects().isEmpty()) {
            var shortest = PotionTracker.get().getCurrentEffects().stream().min(java.util.Comparator.comparingInt(PotionTracker.EffectInfo::durationTicks)).orElseThrow();
            summary += " · next " + shortest.displayName() + " " + shortest.formattedDuration();
        }
    }
    public int beneficialCount() { return beneficialCount; }
    public int harmfulCount() { return harmfulCount; }
    public String summary() { return summary; }
    @Override public String getStatusText() { return summary(); }
}
