package com.pvpclient.module;

/**
 * ClickGUI categories, in the exact order shown by the reference layout.
 */
public enum ModuleCategory {
    COMBAT("Combat", "\u2694"),
    MOVEMENT("Movement", "\uD83D\uDEB2"),
    RENDER("Render", "\u2726"),
    PLAYER("Player", "\u263A"),
    MISC("Misc", "\u2699");

    private final String displayName;
    private final String icon;

    ModuleCategory(String displayName, String icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }
}
