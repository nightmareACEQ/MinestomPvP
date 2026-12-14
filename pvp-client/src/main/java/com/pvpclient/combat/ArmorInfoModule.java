package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class ArmorInfoModule extends CombatInsightModule {
    public ArmorInfoModule() {
        super("ArmorInfo", "Armor points and toughness readout", Metric.ARMOR_INFO);
    }
}
