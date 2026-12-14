package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class ProjectileInfoModule extends CombatInsightModule {
    public ProjectileInfoModule() {
        super("ProjectileInfo", "Pearl and wind-charge stock information", Metric.PROJECTILE_INFO);
    }
}
