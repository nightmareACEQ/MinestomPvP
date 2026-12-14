package com.pvpclient.movement;

/** Feature-specific movement telemetry. */
public final class MovementStatsModule extends MovementInsightModule {
    public MovementStatsModule() { super("MovementStats", "Sprint, horizontal speed and vertical movement telemetry", Metric.STATS); }
}
