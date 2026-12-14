package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class WindChargeInventoryModule extends CombatInsightModule {
    public WindChargeInventoryModule() {
        super("WindChargeInventory", "Wind-charge total and hotbar inventory", Metric.WIND_CHARGE_INVENTORY);
    }
}
