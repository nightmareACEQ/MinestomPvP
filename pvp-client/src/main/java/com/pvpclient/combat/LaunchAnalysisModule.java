package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class LaunchAnalysisModule extends CombatInsightModule {
    public LaunchAnalysisModule() {
        super("LaunchAnalysis", "Three-axis launch velocity analysis", Metric.LAUNCH_ANALYSIS);
    }
}
