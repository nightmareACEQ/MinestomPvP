package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class DamageCalcModule extends CombatInsightModule {
    public DamageCalcModule() {
        super("DamageCalc", "Vanilla-derived held-weapon melee damage estimate", Metric.DAMAGE_CALC);
    }
}
