package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class StunSlamAnalysisModule extends CombatInsightModule {
    public StunSlamAnalysisModule() {
        super("StunSlamAnalysis", "Stun-slam session attempt and success telemetry", Metric.STUN_SLAM_ANALYSIS);
    }
}
