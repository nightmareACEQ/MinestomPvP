package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class WeaponAttributesModule extends CombatInsightModule {
    public WeaponAttributesModule() {
        super("WeaponAttributes", "Attack-damage attribute and held weapon details", Metric.WEAPON_ATTRIBUTES);
    }
}
