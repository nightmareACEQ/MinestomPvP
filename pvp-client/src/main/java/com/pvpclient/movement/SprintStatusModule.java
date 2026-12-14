package com.pvpclient.movement;

/** Feature-specific movement telemetry. */
public final class SprintStatusModule extends MovementInsightModule {
    public SprintStatusModule() { super("SprintStatus", "Sprint state and forward-input status", Metric.SPRINT_STATUS); }
}
