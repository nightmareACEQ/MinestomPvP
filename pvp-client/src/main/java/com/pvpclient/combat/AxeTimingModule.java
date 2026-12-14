package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Axe timing: attack cooldown for axes (slower than swords), shield-disable
 * window prediction and time until the next full-damage axe hit.
 */
public class AxeTimingModule extends Module {
    private final NumberSetting disableWindowMs = registerSetting(
            new NumberSetting("Disable window", "Ms a shield stays disabled after an axe hit", 1600, 500, 4000, 100));

    private float cooldown;
    private long msUntilFullDamage;
    private boolean holdingAxe;

    public AxeTimingModule() {
        super("AxeTiming", "Axe cooldown and shield-disable window timing", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        holdingAxe = !player.getMainHandStack().isEmpty()
                && player.getMainHandStack().getItem().toString().contains("axe");
        cooldown = player.getAttackCooldownProgress(0.5f);
        double perTick = player.getAttackCooldownProgressPerTick();
        msUntilFullDamage = perTick <= 0 ? 0 : (long) ((1.0 - cooldown) / perTick * 50.0);
    }

    public boolean isHoldingAxe() {
        return holdingAxe;
    }

    public long getMsUntilFullDamage() {
        return msUntilFullDamage;
    }

    public long getDisableWindowRemainingMs() {
        return CombatState.get().stunSlamWindowRemainingMs(disableWindowMs.getValue().longValue());
    }

    public String summary() {
        if (!holdingAxe) {
            return "No axe held";
        }
        return String.format("Cooldown %.0f%% in %dms", cooldown * 100, msUntilFullDamage);
    }
    @Override public String getStatusText() { return summary(); }
}
