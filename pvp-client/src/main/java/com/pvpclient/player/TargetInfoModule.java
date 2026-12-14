package com.pvpclient.player;

/** Feature-specific player telemetry. */
public final class TargetInfoModule extends PlayerInsightModule {
    public TargetInfoModule() { super("TargetInfo", "Current target identification and health information", Metric.TARGET); }
}
