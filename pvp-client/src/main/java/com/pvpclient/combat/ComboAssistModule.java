package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import net.minecraft.client.MinecraftClient;

/**
 * Combo assistance: combo counter, combo timer, best combo and combo
 * milestones. Data feeds the Combat Stats HUD.
 */
public class ComboAssistModule extends Module {
    private final NumberSetting windowSeconds = registerSetting(
            new NumberSetting("Window", "Seconds between hits to keep a combo", 3.0, 1.0, 10.0, 0.5));
    private final NumberSetting milestone = registerSetting(
            new NumberSetting("Milestone", "Notify at this combo length", 5, 2, 20, 1));
    private final BooleanSetting showTimer = registerSetting(
            new BooleanSetting("Show timer", "Show combo timer in Combat Indicators", true));

    public ComboAssistModule() {
        super("ComboAssist", "Combo counter, timer and milestones", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        CombatState state = CombatState.get();
        if (state.getComboHits() == milestone.getInt() && System.currentTimeMillis() - state.getLastHitMs() < 500) {
            var notifications = PvPClientNotifications.get();
            if (notifications != null) {
                notifications.notifyCombat("Combo", state.getComboHits() + " hits in a row");
            }
        }
    }

    public int getCombo() {
        return CombatState.get().getComboHits();
    }

    public int getBestCombo() {
        return CombatState.get().getBestCombo();
    }

    public long getComboDurationMs() {
        CombatState state = CombatState.get();
        return state.getComboHits() == 0 ? 0 : System.currentTimeMillis() - state.getComboStartMs();
    }

    public double getAccuracy() {
        CombatState state = CombatState.get();
        int total = state.getTotalHits() + state.getTotalMisses();
        return total == 0 ? 0.0 : (double) state.getTotalHits() / total;
    }
}
