package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class PositioningModule extends CombatInsightModule {
    public PositioningModule() {
        super("Positioning", "Target range and relative elevation", Metric.POSITIONING);
    }
}
