package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class KnockbackInfoModule extends CombatInsightModule {
    public KnockbackInfoModule() {
        super("KnockbackInfo", "Target velocity readout for knockback analysis", Metric.KNOCKBACK_INFO);
    }
}
