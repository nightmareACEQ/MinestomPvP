package com.pvpclient.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/**
 * Slider setting with a configurable range and step.
 */
public class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, String description, double defaultValue, double min, double max, double step) {
        super(name, description, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
        setValue(clamp(defaultValue));
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }

    public double clamp(double value) {
        double clamped = Math.max(min, Math.min(max, value));
        if (step > 0) {
            clamped = Math.round(clamped / step) * step;
        }
        return clamped;
    }

    public float getFloat() {
        return getValue().floatValue();
    }

    public int getInt() {
        return getValue().intValue();
    }

    @Override
    public void setValue(Double value) {
        if (value != null) {
            super.setValue(clamp(value));
        }
    }

    @Override
    public JsonElement serialize() {
        return num(getValue());
    }

    @Override
    public void deserialize(JsonElement element) {
        Double value = asDouble(element);
        if (value != null) {
            setValue(value);
        }
    }
}
