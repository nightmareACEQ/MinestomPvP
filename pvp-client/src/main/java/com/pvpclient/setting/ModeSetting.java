package com.pvpclient.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;

/**
 * Dropdown setting with a fixed list of modes.
 */
public class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String name, String description, String defaultMode, List<String> modes) {
        super(name, description, defaultMode);
        if (modes == null || modes.isEmpty()) {
            throw new IllegalArgumentException("ModeSetting requires at least one mode");
        }
        this.modes = List.copyOf(modes);
        if (!modes.contains(defaultMode)) {
            setValue(modes.get(0));
        }
    }

    public List<String> getModes() {
        return modes;
    }

    public int getIndex() {
        int index = modes.indexOf(getValue());
        return index < 0 ? 0 : index;
    }

    public void cycle() {
        setValue(modes.get((getIndex() + 1) % modes.size()));
    }

    public void setIndex(int index) {
        if (index >= 0 && index < modes.size()) {
            setValue(modes.get(index));
        }
    }

    public boolean is(String mode) {
        return getValue().equalsIgnoreCase(mode);
    }

    @Override
    public void setValue(String value) {
        if (value != null) {
            for (String mode : modes) {
                if (mode.equalsIgnoreCase(value)) {
                    super.setValue(mode);
                    return;
                }
            }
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
