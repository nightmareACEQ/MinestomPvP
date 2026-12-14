package com.pvpclient.movement;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import net.minecraft.client.Minecraft;

/** Shared movement telemetry with a feature-specific measurement per module. */
public class MovementInsightModule extends Module {
    public enum Metric { SPRINT_STATUS, W_TAP, S_TAP, SPRINT_RESET, SPEED, JUMP, STATS }
    private final Metric metric;
    private final NumberSetting threshold = registerSetting(new NumberSetting("Threshold", "Speed or timing threshold", 0.2, 0.0, 2.0, 0.05));
    private final BooleanSetting showVertical = registerSetting(new BooleanSetting("Show vertical", "Include vertical velocity", true));
    private String summary = "Waiting for player";
    private long lastSprintToggle;
    private int sprintTransitions;
    private boolean previousSprinting;

    protected MovementInsightModule(String name, String description, Metric metric) {
        super(name, description, ModuleCategory.MOVEMENT);
        this.metric = metric;
    }

    @Override
    protected void onTick(Minecraft client) {
        var player = client.player;
        if (player == null) { summary = "Waiting for player"; return; }
        boolean forward = client.options.forwardKey.isPressed();
        boolean back = client.options.backKey.isPressed();
        boolean sprint = player.isSprinting();
        double horizontal = Math.sqrt(player.getDeltaMovement().x * player.getDeltaMovement().x + player.getDeltaMovement().z * player.getDeltaMovement().z);
        if (sprint != previousSprinting) {
            sprintTransitions++;
            lastSprintToggle = System.currentTimeMillis();
            previousSprinting = sprint;
        }
        switch (metric) {
            case SPRINT_STATUS -> summary = "Sprint " + (sprint ? "ON" : "OFF") + " · forward " + (forward ? "held" : "idle");
            case W_TAP -> summary = "Forward " + (forward ? "held" : "released") + " · sprint " + (sprint ? "on" : "off");
            case S_TAP -> summary = "Back " + (back ? "held" : "idle") + " · forward " + (forward ? "held" : "idle");
            case SPRINT_RESET -> summary = "Sprint transitions " + sprintTransitions + " · last " + (lastSprintToggle == 0 ? "—" : (System.currentTimeMillis() - lastSprintToggle) + "ms");
            case SPEED -> summary = String.format("Horizontal %.3f blocks/tick", horizontal);
            case JUMP -> summary = String.format("Jump %s · vertical %.3f", player.isOnGround() ? "grounded" : "airborne", player.getDeltaMovement().y);
            case STATS -> summary = String.format("Speed %.3f · sprint %s · %s", horizontal, sprint ? "on" : "off", showVertical.getValue() ? String.format("Y %.3f", player.getDeltaMovement().y) : "vertical hidden");
        }
        if (horizontal < threshold.getValue() && metric == Metric.SPEED) summary += " · below threshold";
    }

    @Override public String getStatusText() { return summary; }
    public String summary() { return summary; }
}
