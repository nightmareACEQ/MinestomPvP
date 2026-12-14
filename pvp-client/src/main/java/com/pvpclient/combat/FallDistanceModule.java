package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class FallDistanceModule extends CombatInsightModule {
    public FallDistanceModule() {
        super("FallDistance", "Local fall distance and critical-hit context", Metric.FALL_DISTANCE);
    }
}
