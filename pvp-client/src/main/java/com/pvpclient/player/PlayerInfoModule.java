package com.pvpclient.player;

/** Feature-specific player telemetry. */
public final class PlayerInfoModule extends PlayerInsightModule {
    public PlayerInfoModule() { super("PlayerInfo", "Local health, absorption and armor summary", Metric.PLAYER); }
}
