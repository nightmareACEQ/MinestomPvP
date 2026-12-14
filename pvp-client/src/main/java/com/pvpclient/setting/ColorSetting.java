package com.pvpclient.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/**
 * Color setting stored as a packed ARGB int.
 */
public class ColorSetting extends Setting<Integer> {
    public ColorSetting(String name, String description, int defaultArgb) {
        super(name, description, defaultArgb);
    }

    public int getRed() {
        return (getValue() >> 16) & 0xFF;
    }

    public int getGreen() {
        return (getValue() >> 8) & 0xFF;
    }

    public int getBlue() {
        return getValue() & 0xFF;
    }

    public int getAlpha() {
        return (getValue() >>> 24) & 0xFF;
    }

    public int withAlpha(int alpha) {
        return (alpha << 24) | (getValue() & 0x00FFFFFF);
    }

    @Override
    public JsonElement serialize() {
        return new JsonPrimitive(getValue());
    }

    @Override
    public void deserialize(JsonElement element) {
        Double value = asDouble(element);
        if (value != null) {
            setValue(value.intValue());
        }
    }
}
