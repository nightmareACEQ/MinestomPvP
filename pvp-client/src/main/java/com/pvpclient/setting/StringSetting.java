package com.pvpclient.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/**
 * Free-text setting (custom labels, messages, profile names, ...).
 */
public class StringSetting extends Setting<String> {
    private final int maxLength;

    public StringSetting(String name, String description, String defaultValue, int maxLength) {
        super(name, description, defaultValue);
        this.maxLength = Math.max(1, maxLength);
    }

    public int getMaxLength() {
        return maxLength;
    }

    @Override
    public void setValue(String value) {
        if (value != null) {
            super.setValue(value.length() > maxLength ? value.substring(0, maxLength) : value);
        }
    }

    @Override
    public JsonElement serialize() {
        return new JsonPrimitive(getValue());
    }

    @Override
    public void deserialize(JsonElement element) {
        String value = asString(element);
        if (value != null) {
            setValue(value);
        }
    }
}
