package com.pvpclient.player;

/** Feature-specific player telemetry. */
public final class CombatStatusModule extends PlayerInsightModule {
    public CombatStatusModule() { super("CombatStatus", "Current tracked combat state and combo telemetry", Metric.COMBAT); }
}
