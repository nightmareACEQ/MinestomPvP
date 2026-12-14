package com.pvpclient.movement;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;

/** Holds vanilla sprint while forward input and vanilla eligibility conditions are met. */
public final class AutoSprintModule extends Module {
    private final BooleanSetting allowSideways = registerSetting(new BooleanSetting("Allow sideways", "Keep sprint when moving sideways while forward is held", false));
    private final BooleanSetting requireForward = registerSetting(new BooleanSetting("Require forward", "Only sprint while the forward key is held", true));
    private String status = "Idle";

    public AutoSprintModule() { super("AutoSprint", "Automatically maintains sprint when eligible", ModuleCategory.MOVEMENT); }

    @Override
    protected void onTick(MinecraftClient client) {
        if (client.player == null) return;
        var player = client.player;
        boolean forward = client.options.forwardKey.isPressed();
        boolean sideways = client.options.leftKey.isPressed() || client.options.rightKey.isPressed();
        boolean eligible = !player.isSneaking() && !player.isTouchingWater() && player.getHungerManager().getFoodLevel() > 6;
        boolean wantsSprint = eligible && (requireForward.getValue() ? forward : forward || (allowSideways.getValue() && sideways));
        player.setSprinting(wantsSprint);
        status = wantsSprint ? "Sprinting" : eligible ? "No movement input" : "Vanilla sprint conditions not met";
    }

    public String status() { return status; }
    @Override public String getStatusText() { return status(); }
}
