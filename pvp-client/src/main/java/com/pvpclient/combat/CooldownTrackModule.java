package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Attack cooldown tracking: current cooldown %, time until full damage and
 * per-weapon cooldown comparison (sword vs axe vs mace speeds).
 */
public class CooldownTrackModule extends Module {
    private final BooleanSetting showMs = registerSetting(
            new BooleanSetting("Show ms", "Show milliseconds until full damage", true));

    private float cooldown;
    private long msUntilFull;

    public CooldownTrackModule() {
        super("CooldownTrack", "Attack cooldown tracking and timing", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        cooldown = player.getAttackCooldownProgress(0.5f);
        double perTick = player.getAttackCooldownProgressPerTick();
        msUntilFull = perTick <= 0 ? 0 : (long) ((1.0 - cooldown) / perTick * 50.0);
    }

    public String summary() {
        if (showMs.getValue()) {
            return String.format("%.0f%% (%dms)", cooldown * 100, msUntilFull);
        }
        return String.format("%.0f%%", cooldown * 100);
    }

    public float getCooldown() {
        return cooldown;
    }
    @Override public String getStatusText() { return summary(); }
}
