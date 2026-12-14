package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.ColorSetting;
import com.pvpclient.util.CombatState;
import net.minecraft.client.MinecraftClient;

/**
 * Shield disable indicator: shows DISABLED / BLOCKING / OPEN with a
 * configurable color per state. Consumed by Combat Indicators HUD.
 */
public class ShieldIndicatorModule extends Module {
    private final ColorSetting disabledColor = registerSetting(
            new ColorSetting("Disabled color", "Color when the target shield is disabled", 0xFF4ADE80));
    private final ColorSetting blockingColor = registerSetting(
            new ColorSetting("Blocking color", "Color when the target is blocking", 0xFFF87171));
    private final ColorSetting openColor = registerSetting(
            new ColorSetting("Open color", "Color when the target is not blocking", 0xFF9A9AA8));

    private String state = "OPEN";
    private int color = 0xFF9A9AA8;

    public ShieldIndicatorModule() {
        super("ShieldIndicator", "Shield disable state indicator", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        boolean disabled = CombatState.get().getLastAxeHitMs() > 0
                && System.currentTimeMillis() - CombatState.get().getLastAxeHitMs() < 1600
                && !CombatState.get().isTargetBlocking();
        if (disabled) {
            state = "DISABLED";
            color = disabledColor.getValue();
        } else if (CombatState.get().isTargetBlocking()) {
            state = "BLOCKING";
            color = blockingColor.getValue();
        } else {
            state = "OPEN";
            color = openColor.getValue();
        }
    }

    public String getState() {
        return state;
    }

    public int getColor() {
        return color;
    }
}
