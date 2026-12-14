package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.ColorSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.CombatUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Critical-hit readiness indicator: can-crit state, cooldown %, fall distance.
 * Data is consumed by the Combat Indicators HUD.
 */
public class CritInfoModule extends Module {
    private final BooleanSetting showFallDistance = registerSetting(
            new BooleanSetting("Show fall", "Include fall distance in the indicator", true));
    private final BooleanSetting showCooldown = registerSetting(
            new BooleanSetting("Show cooldown", "Include attack cooldown in the indicator", true));
    private final NumberSetting warnFall = registerSetting(
            new NumberSetting("Warn fall", "Highlight when fall distance is below this", 0.1, 0.0, 2.0, 0.05));
    private final ColorSetting readyColor = registerSetting(
            new ColorSetting("Ready color", "Color when a crit is ready", 0xFF4ADE80));
    private final ColorSetting notReadyColor = registerSetting(
            new ColorSetting("Not ready color", "Color when a crit is not ready", 0xFFF87171));

    private boolean critReady;
    private float cooldown;
    private float fallDistance;

    public CritInfoModule() {
        super("CritInfo", "Critical-hit readiness indicator", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        fallDistance = CombatState.get().getFallDistance();
        cooldown = player.getAttackCooldownProgress(0.5f);
        critReady = CombatUtil.canCrit(player, fallDistance) && cooldown >= 0.9f;
    }

    public boolean isCritReady() {
        return critReady;
    }

    public float getCooldown() {
        return cooldown;
    }

    public float getFallDistance() {
        return fallDistance;
    }

    public String summary() {
        StringBuilder builder = new StringBuilder(critReady ? "CRIT READY" : "No crit");
        if (showCooldown.getValue()) {
            builder.append(String.format(" %.0f%%", cooldown * 100));
        }
        if (showFallDistance.getValue()) {
            builder.append(String.format(" fall %.2f", fallDistance));
        }
        return builder.toString();
    }

    public int summaryColor() {
        return critReady ? readyColor.getValue() : notReadyColor.getValue();
    }
    @Override public String getStatusText() { return summary(); }
}
