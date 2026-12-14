package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.CombatUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

/**
 * Stunweb timing: predicts the best moment to place a cobweb (target speed,
 * distance to the placement block, trap duration estimate).
 */
public class StunwebTimingModule extends Module {
    private final NumberSetting predictSeconds = registerSetting(
            new NumberSetting("Predict", "Seconds of movement to predict ahead", 0.5, 0.1, 2.0, 0.1));

    private double targetSpeed;
    private double distanceToFeet;
    private long estimatedTrapMs;
    private boolean goodTiming;

    public StunwebTimingModule() {
        super("StunwebTiming", "Stunweb placement timing prediction", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        LivingEntity target = CombatState.get().getTarget();
        if (target == null || client.player == null) {
            goodTiming = false;
            return;
        }
        targetSpeed = target.getVelocity().length();
        distanceToFeet = target.distanceTo(client.player);
        double predictedDistance = distanceToFeet - targetSpeed * predictSeconds.getValue();
        boolean trapped = CombatUtil.isInCobweb(client.world, target);
        goodTiming = predictedDistance <= 4.0 && !trapped;
        estimatedTrapMs = trapped ? CombatState.get().getTargetTrapDurationMs() : 0;
    }

    public boolean isGoodTiming() {
        return goodTiming;
    }

    public String summary() {
        if (goodTiming) {
            return String.format("Place now (%.1f m/s, %.1fm)", targetSpeed, distanceToFeet);
        }
        return String.format("Wait (%.1f m/s, %.1fm)", targetSpeed, distanceToFeet);
    }
    @Override public String getStatusText() { return summary(); }
}
