package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class StunSlamModule extends CombatInsightModule {
    public StunSlamModule() {
        super("StunSlam", "Axe stun window and fall-distance cueing", Metric.STUN_SLAM);
    }
}
