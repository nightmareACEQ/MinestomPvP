package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class SmashInfoModule extends CombatInsightModule {
    public SmashInfoModule() {
        super("SmashInfo", "Mace smash context and Density level", Metric.SMASH_INFO);
    }
}
