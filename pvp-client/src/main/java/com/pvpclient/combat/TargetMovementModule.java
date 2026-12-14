package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class TargetMovementModule extends CombatInsightModule {
    public TargetMovementModule() {
        super("TargetMovement", "Target speed and horizontal movement vector", Metric.TARGET_MOVEMENT);
    }
}
