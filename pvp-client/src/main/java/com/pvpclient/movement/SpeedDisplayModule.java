package com.pvpclient.movement;

/** Feature-specific movement telemetry. */
public final class SpeedDisplayModule extends MovementInsightModule {
    public SpeedDisplayModule() { super("SpeedDisplay", "Horizontal movement speed in blocks per tick", Metric.SPEED); }
}
