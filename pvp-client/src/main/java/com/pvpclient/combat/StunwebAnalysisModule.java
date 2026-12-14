package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.util.CombatState;
import net.minecraft.client.MinecraftClient;

/**
 * Stunweb scenario analysis: attempts, successes, success rate and current
 * trap state. Data feeds the training system.
 */
public class StunwebAnalysisModule extends Module {
    private final BooleanSetting showRate = registerSetting(
            new BooleanSetting("Show rate", "Include success rate in the summary", true));

    public StunwebAnalysisModule() {
        super("StunwebAnalysis", "Stunweb attempts, successes and success rate", ModuleCategory.COMBAT);
    }

    public String summary() {
        CombatState state = CombatState.get();
        StringBuilder builder = new StringBuilder(String.format("Stunweb %d/%d", state.getStunwebSuccesses(), state.getStunwebAttempts()));
        if (showRate.getValue()) {
            builder.append(String.format(" %.0f%%", state.getStunwebSuccessRate() * 100));
        }
        if (state.isTargetTrapped()) {
            builder.append(" TRAPPED");
        }
        return builder.toString();
    }
    @Override public String getStatusText() { return summary(); }
}
