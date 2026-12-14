package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class MaceCritModule extends CombatInsightModule {
    public MaceCritModule() {
        super("MaceCrit", "Mace-held fall distance cue", Metric.MACE_CRIT);
    }
}
