package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class MaceTrainingModule extends CombatInsightModule {
    public MaceTrainingModule() {
        super("MaceTraining", "Mace practice session performance metrics", Metric.MACE_TRAINING);
    }
}
