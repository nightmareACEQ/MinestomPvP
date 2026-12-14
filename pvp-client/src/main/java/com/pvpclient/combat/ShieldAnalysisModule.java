package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.util.CombatState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;

/**
 * Shield interaction analysis: facing angle (shields only block frontal
 * attacks), block uptime and recommended counter (axe / wait / strafe).
 */
public class ShieldAnalysisModule extends Module {
    private final BooleanSetting showFacing = registerSetting(
            new BooleanSetting("Show facing", "Include facing angle in the summary", true));

    private double facingAngle = -1;
    private double blockUptime;
    private String recommendation = "None";

    public ShieldAnalysisModule() {
        super("ShieldAnalysis", "Shield facing, block uptime and counters", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        LivingEntity target = CombatState.get().getTarget();
        if (player == null || target == null) {
            facingAngle = -1;
            recommendation = "None";
            return;
        }
        double dx = player.getX() - target.getX();
        double dz = player.getZ() - target.getZ();
        double targetYaw = Math.toRadians(target.getYaw());
        double attackAngle = Math.atan2(-dx, dz);
        facingAngle = Math.abs(Math.toDegrees(attackAngle - targetYaw));
        if (facingAngle > 180) {
            facingAngle = 360 - facingAngle;
        }
        blockUptime = target.isBlocking() ? CombatState.get().getTargetBlockDurationMs() / 1000.0 : 0.0;
        if (target.isBlocking()) {
            recommendation = facingAngle <= 90 ? "Axe disable" : "Strike now (behind shield)";
        } else {
            recommendation = "Pressure";
        }
    }

    public String summary() {
        StringBuilder builder = new StringBuilder(recommendation);
        if (showFacing.getValue() && facingAngle >= 0) {
            builder.append(String.format(" %.0f°", facingAngle));
        }
        return builder.toString();
    }
    @Override public String getStatusText() { return summary(); }
}
