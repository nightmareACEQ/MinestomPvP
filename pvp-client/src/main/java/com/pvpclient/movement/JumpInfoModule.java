package com.pvpclient.movement;

/** Feature-specific movement telemetry. */
public final class JumpInfoModule extends MovementInsightModule {
    public JumpInfoModule() { super("JumpInfo", "Grounded state and vertical velocity", Metric.JUMP); }
}
