package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Attack cooldown awareness + timing gate. When enabled, attacks are delayed
 * until the cooldown reaches the configured threshold (prevents weak hits).
 * Exposes {@link #isAttackAllowed} for attack-assist modules.
 */
public class AttackCooldownModule extends Module {
    private final NumberSetting threshold = registerSetting(
            new NumberSetting("Threshold", "Minimum cooldown before attacking", 0.9, 0.0, 1.0, 0.05));
    private final BooleanSetting showBar = registerSetting(
            new BooleanSetting("Show bar", "Show cooldown bar in Combat Indicators", true));
    private final BooleanSetting blockWeakHits = registerSetting(
            new BooleanSetting("Block weak hits", "Block attacks below the threshold", true));

    private float cooldown = 1.0f;

    public AttackCooldownModule() {
        super("AttackCooldown", "Attack cooldown awareness and timing gate", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        cooldown = player.getAttackCooldownProgress(0.5f);
    }

    public boolean isAttackAllowed() {
        return !blockWeakHits.getValue() || cooldown >= threshold.getValue();
    }

    public float getCooldown() {
        return cooldown;
    }

    public NumberSetting getThreshold() {
        return threshold;
    }
}
