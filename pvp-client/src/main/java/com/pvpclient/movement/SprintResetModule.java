package com.pvpclient.movement;

/** Feature-specific movement telemetry. */
public final class SprintResetModule extends MovementInsightModule {
    public SprintResetModule() { super("SprintReset", "Observed sprint transition count and recency", Metric.SPRINT_RESET); }
}
