package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class WindChargeAwareModule extends CombatInsightModule {
    public WindChargeAwareModule() {
        super("WindChargeAware", "Wind-charge inventory and launch awareness", Metric.WIND_CHARGE_AWARE);
    }
}
