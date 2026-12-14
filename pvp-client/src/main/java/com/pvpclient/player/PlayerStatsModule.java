package com.pvpclient.player;

/** Feature-specific player telemetry. */
public final class PlayerStatsModule extends PlayerInsightModule {
    public PlayerStatsModule() { super("PlayerStats", "Session hit, miss, accuracy and combo statistics", Metric.STATS); }
}
