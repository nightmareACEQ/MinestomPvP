package com.pvpclient.player;

/** Feature-specific player telemetry. */
public final class EquipmentInfoModule extends PlayerInsightModule {
    public EquipmentInfoModule() { super("EquipmentInfo", "Armor-piece count, durability and offhand information", Metric.EQUIPMENT); }
}
