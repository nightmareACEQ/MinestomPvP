package com.pvpclient.combat;

/** Focused combat telemetry feature with its own keybind and configurable thresholds. */
public final class AttributeInspectModule extends CombatInsightModule {
    public AttributeInspectModule() {
        super("AttributeInspect", "Attack and armor-related attribute inspector", Metric.ATTRIBUTE_INSPECT);
    }
}
