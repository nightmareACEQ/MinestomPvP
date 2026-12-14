package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class RangeInfoModule extends CombatInsightModule {
    public RangeInfoModule() {
        super("RangeInfo", "Target range compared with configured scan range", Metric.RANGE_INFO);
    }
}
