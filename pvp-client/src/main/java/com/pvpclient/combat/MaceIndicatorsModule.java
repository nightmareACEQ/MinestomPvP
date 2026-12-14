package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class MaceIndicatorsModule extends CombatInsightModule {
    public MaceIndicatorsModule() {
        super("MaceIndicators", "Compact mace and fall-distance display", Metric.MACE_INDICATORS);
    }
}
