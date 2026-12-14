package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.CombatUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

/**
 * Cobweb target detection: alerts when the target becomes trapped, tracks
 * trap duration and counts successful traps.
 */
public class CobwebDetectModule extends Module {
    private final BooleanSetting notifyOnTrap = registerSetting(
            new BooleanSetting("Notify on trap", "Notify when the target is trapped", true));
    private final NumberSetting minTrapMs = registerSetting(
            new NumberSetting("Min trap", "Minimum trap ms to count as a success", 500, 0, 5000, 100));

    private boolean wasTrapped;
    private long trappedSinceMs;
    private int trapsDetected;

    public CobwebDetectModule() {
        super("CobwebDetect", "Detects trapped targets and counts traps", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        LivingEntity target = CombatState.get().getTarget();
        boolean trapped = target != null && client.world != null && CombatUtil.isInCobweb(client.world, target);
        if (trapped && !wasTrapped) {
            trapsDetected++;
            trappedSinceMs = System.currentTimeMillis();
            if (notifyOnTrap.getValue()) {
                var notifications = PvPClientNotifications.get();
                if (notifications != null) {
                    notifications.notifyCombat("Stunweb", "Target trapped");
                }
            }
        }
        if (!trapped && wasTrapped && trappedSinceMs > 0) {
            long duration = System.currentTimeMillis() - trappedSinceMs;
            if (duration >= minTrapMs.getValue()) CombatState.get().onStunwebSuccess();
            trappedSinceMs = 0;
        }
        wasTrapped = trapped;
    }

    public int getTrapsDetected() {
        return trapsDetected;
    }

    public String summary() {
        LivingEntity target = CombatState.get().getTarget();
        if (target != null && CombatState.get().isTargetTrapped()) {
            return "Trapped " + (trappedSinceMs == 0 ? 0 : System.currentTimeMillis() - trappedSinceMs) + "ms";
        }
        return "Traps " + trapsDetected;
    }
    @Override public String getStatusText() { return summary(); }
}
