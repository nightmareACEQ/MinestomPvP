package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class ReachInspectorModule extends CombatInsightModule {
    public ReachInspectorModule() {
        super("ReachInspector", "Observed target distance without changing reach", Metric.REACH_INSPECTOR);
    }
}
