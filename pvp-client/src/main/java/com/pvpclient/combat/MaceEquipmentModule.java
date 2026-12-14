package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class MaceEquipmentModule extends CombatInsightModule {
    public MaceEquipmentModule() {
        super("MaceEquipment", "Mace inventory and enchantment awareness", Metric.MACE_EQUIPMENT);
    }
}
