package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class WindChargeTimingModule extends CombatInsightModule {
    public WindChargeTimingModule() {
        super("WindChargeTiming", "Target velocity and wind-charge timing cues", Metric.WIND_CHARGE_TIMING);
    }
}
