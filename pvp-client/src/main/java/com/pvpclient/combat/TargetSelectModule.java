package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.ModeSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.TargetUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

import java.util.List;

/**
 * Target selection: nearest / lowest-health / crosshair / manual lock with
 * range, FOV and line-of-sight filters. Feeds every other combat module.
 */
public class TargetSelectModule extends Module {
    private final ModeSetting mode = registerSetting(
            new ModeSetting("Mode", "Target selection mode", "Nearest", List.of("Nearest", "Lowest Health", "Crosshair", "Manual")));
    private final NumberSetting range = registerSetting(
            new NumberSetting("Range", "Maximum target distance", 6.0, 3.0, 32.0, 0.5));
    private final NumberSetting fov = registerSetting(
            new NumberSetting("FOV", "Field of view in degrees (180 = any)", 180.0, 30.0, 180.0, 5.0));
    private final BooleanSetting requireLineOfSight = registerSetting(
            new BooleanSetting("Line of sight", "Only target players with line of sight", false));
    private final BooleanSetting lockTarget = registerSetting(
            new BooleanSetting("Lock target", "Keep the current target until it dies or leaves range", true));

    private LivingEntity manualTarget;

    public TargetSelectModule() {
        super("TargetSelect", "Target selection with range/FOV/LOS filters", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            CombatState.get().setTarget(null);
            return;
        }
        if (mode.is("Manual")) {
            if (manualTarget != null) {
                CombatState.get().setTarget(manualTarget);
            }
            return;
        }
        if (lockTarget.getValue()) {
            LivingEntity current = CombatState.get().getTarget();
            if (current != null && current.distanceTo(client.player) <= range.getValue()) {
                return;
            }
        }
        LivingEntity found = TargetUtil.findTarget(client, mode.getValue(), range.getValue(), fov.getValue(), requireLineOfSight.getValue());
        CombatState.get().setTarget(found);
    }

    public void setManualTarget(LivingEntity target) {
        this.manualTarget = target;
        CombatState.get().setTarget(target);
    }

    public ModeSetting getMode() {
        return mode;
    }

    public NumberSetting getRange() {
        return range;
    }

    @Override public String getStatusText() {
        LivingEntity target = CombatState.get().getTarget();
        var player = net.minecraft.client.MinecraftClient.getInstance().player;
        return target == null || player == null ? "No target · " + mode.getValue() : target.getName().getString() + " · " + String.format("%.1fm", target.distanceTo(player));
    }
}
