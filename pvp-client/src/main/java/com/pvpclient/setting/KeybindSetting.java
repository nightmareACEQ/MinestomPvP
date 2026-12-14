package com.pvpclient.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/**
 * Keybind setting storing the platform key code; -1 means unbound.
 */
public class KeybindSetting extends Setting<Integer> {
    public KeybindSetting(String name, String description, int defaultKey) {
        super(name, description, defaultKey);
    }

    public boolean isBound() {
        return getValue() != -1;
    }

    public boolean matches(int keyCode) {
        return isBound() && getValue() == keyCode;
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
