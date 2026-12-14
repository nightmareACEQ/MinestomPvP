package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class MaceMechanicsModule extends CombatInsightModule {
    public MaceMechanicsModule() {
        super("MaceMechanics", "Mace enchantments and equipment mechanics", Metric.MACE_MECHANICS);
    }
}
