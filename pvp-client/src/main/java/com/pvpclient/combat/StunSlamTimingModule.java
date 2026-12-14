package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class StunSlamTimingModule extends CombatInsightModule {
    public StunSlamTimingModule() {
        super("StunSlamTiming", "Stun-slam timing window and target range", Metric.STUN_SLAM_TIMING);
    }
}
