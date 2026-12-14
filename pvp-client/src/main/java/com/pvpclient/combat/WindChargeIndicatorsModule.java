package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class WindChargeIndicatorsModule extends CombatInsightModule {
    public WindChargeIndicatorsModule() {
        super("WindChargeIndicators", "Compact wind-charge and fall indicators", Metric.WIND_CHARGE_INDICATORS);
    }
}
