package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class PotionAssistModule extends CombatInsightModule {
    public PotionAssistModule() {
        super("PotionAssist", "Active effect count and health context", Metric.POTION_ASSIST);
    }
}
