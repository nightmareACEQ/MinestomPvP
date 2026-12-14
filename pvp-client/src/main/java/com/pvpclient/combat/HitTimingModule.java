package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import net.minecraft.client.MinecraftClient;

/**
 * Hit timing analysis: time since last hit, optimal attack window, miss rate
 * and average time between hits.
 */
public class HitTimingModule extends Module {
    private final NumberSetting optimalWindowMs = registerSetting(
            new NumberSetting("Optimal window", "Ideal ms between hits for full damage", 600, 200, 2000, 50));
    private final BooleanSetting showMissRate = registerSetting(
            new BooleanSetting("Show miss rate", "Include miss rate in the indicator", true));

    public HitTimingModule() {
        super("HitTiming", "Hit timing and miss-rate analysis", ModuleCategory.COMBAT);
    }

    public long getTimeSinceLastHitMs() {
        long last = CombatState.get().getLastHitMs();
        return last == 0 ? -1 : System.currentTimeMillis() - last;
    }

    public long getTimeSinceLastAttackMs() {
        long last = CombatState.get().getLastAttackMs();
        return last == 0 ? -1 : System.currentTimeMillis() - last;
    }

    public double getMissRate() {
        CombatState state = CombatState.get();
        int total = state.getTotalHits() + state.getTotalMisses();
        return total == 0 ? 0.0 : (double) state.getTotalMisses() / total;
    }

    public boolean isInOptimalWindow() {
        long since = getTimeSinceLastHitMs();
        return since >= 0 && since <= optimalWindowMs.getValue();
    }

    public String summary() {
        long since = getTimeSinceLastHitMs();
        StringBuilder builder = new StringBuilder("Last hit: " + (since < 0 ? "none" : since + "ms"));
        if (showMissRate.getValue()) {
            builder.append(String.format(" miss %.0f%%", getMissRate() * 100));
        }
        return builder.toString();
    }
    @Override public String getStatusText() { return summary(); }
}
