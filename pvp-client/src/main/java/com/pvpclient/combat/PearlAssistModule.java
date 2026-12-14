package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class PearlAssistModule extends CombatInsightModule {
    public PearlAssistModule() {
        super("PearlAssist", "Ender pearl stock and target distance cues", Metric.PEARL_ASSIST);
    }
}
